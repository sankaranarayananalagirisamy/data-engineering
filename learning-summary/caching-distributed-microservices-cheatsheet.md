# Caching in Distributed Microservices — Interview Cheat Sheet

Quick-reference for system design interviews (principal level). Scan top-to-bottom; each section is a decision aid.

---

## 1. Fundamentals

- **A cache is** a smaller, faster copy of data closer to where it's needed — trades *freshness + memory* for *speed + load offload*.
- **Only works if access is skewed** (not uniform random):
  - **Temporal locality** — recently used → used again soon.
  - **Spatial locality** — accessed X → likely access nearby/related items.
- **Cache is never free**: costs = staleness, memory, complexity/failure surface, cold start.

**Effective latency**

```
Effective latency = h·L_hit + (1−h)·L_miss      (L_miss = cache lookup + backend fetch)
```

- Value is **brutally nonlinear** in hit ratio `h`. Low `h` → cache can be *worse* than none.
- Always state **both** wins: latency **and** origin/DB offload.

**Latency orders of magnitude**


| Layer                       | Approx         |
| --------------------------- | -------------- |
| Local in-process (Caffeine) | ~100 ns – 1 µs |
| Redis/Memcached (same DC)   | ~0.2 – 1 ms    |
| DB (indexed, same DC)       | ~1 – 10 ms     |
| Cross-region RTT            | ~50 – 150 ms   |


**Cache layers (outer catches what inner misses)**

```
Client → CDN/Edge → API Gateway → Service L1 (in-process) → Distributed L2 (Redis) → DB
```

**Which layer, when**

```mermaid
flowchart TD
    U["Client / Browser<br/>HTTP cache · private, per-user<br/>use: personal, short-lived UI state"]
    U --> Q{"Static & shared<br/>across all users?"}
    Q -->|Yes| CDN["CDN / Edge<br/>immutable assets, cacheable API<br/>geo-distributed · biggest offload<br/>use: images, JS/CSS, video segments"]
    Q -->|No| L1["Service L1 · in-process (Caffeine)<br/>sub-µs · per-instance<br/>use: hottest keys, pure memoization"]
    L1 -->|miss| L2["Distributed L2 · Redis<br/>shared, consistent · ~0.5 ms · HA + persist<br/>use: cross-instance state, counters, sessions"]
    L2 -->|miss| DB[("Database<br/>source of truth")]
    CDN -.->|miss / TTL| DB
```



- **L1 local**: fastest, per-instance → N divergent copies, hard to invalidate.
- **L2 distributed**: shared/consistent, but a network hop + a dependency that can fail.
- **Mean and p99 can move in opposite directions** — an extra hop can worsen the tail while improving the mean.

---



## 2. Caching Patterns

**Read patterns**


| Pattern                | Who loads on miss | Notes                                                                                                                   |
| ---------------------- | ----------------- | ----------------------------------------------------------------------------------------------------------------------- |
| **Cache-aside** (lazy) | App               | Most common; memory-efficient; resilient (cache down → read DB); needs invalidation on write; first read always misses. |
| **Read-through**       | Cache layer       | Clean app code, consistent load logic; app coupled to cache.                                                            |


**Write patterns**


| Pattern                 | Behavior                                    | Best for                                             | Watch out                                           |
| ----------------------- | ------------------------------------------- | ---------------------------------------------------- | --------------------------------------------------- |
| **Write-through**       | Write cache + DB synchronously              | Read-after-write must be fresh; read-heavy           | Double-write latency; caches unread data            |
| **Write-back (behind)** | Write cache, async/batch to DB              | Write-heavy, throughput-critical (counters, metrics) | **Data loss** if cache dies pre-flush               |
| **Write-around**        | Write DB only, cache populated on next read | Written data rarely re-read (logs, bulk)             | Read-after-write miss; **must invalidate** or stale |


**Common combos**: cache-aside + write-through (profiles) · cache-aside + write-around (rarely re-read) · read-through + write-back (leaderboards).

- **Delete (invalidate) > update the cache** on write: avoids concurrent-writer lost-update races; cheaper for cold keys.
- **Cache + DB writes are NOT atomic** — no distributed txn; a crash/race between them causes divergence.

---



## 3. Eviction & Expiration

- **Expiration = time (TTL)** → freshness lever. **Eviction = memory pressure** → capacity lever. Independent.
- **Expiration mechanics**: passive (on read) + active (background scan). Redis does both (lazy + probabilistic sampler).

**Eviction policies**


| Policy                   | Bets on                                  | Weakness                                                |
| ------------------------ | ---------------------------------------- | ------------------------------------------------------- |
| **LRU**                  | Recency                                  | **Not scan-resistant** (one-time scan flushes hot keys) |
| **LFU**                  | Frequency                                | Stale frequency (needs aging/decay)                     |
| **FIFO**                 | Insert order                             | Ignores usage                                           |
| **W-TinyLFU** (Caffeine) | Freq admission + recency window          | Best-in-class hit ratio, tiny overhead                  |
| **ARC**                  | Adaptive recency+frequency (ghost lists) | IBM-patented → rare in OSS                              |


- **Scan resistance comes from frequency**, not recency.

**Redis** `maxmemory-policy`: `allkeys-lru`, `allkeys-lfu`, `volatile-`* (only TTL keys), `volatile-ttl`, `noeviction`.

- **Trap**: `volatile-`* with few TTL keys → nothing to evict → writes rejected (acts like `noeviction`).

**Sizing / TTL**

- Size to the **working set** (knee of the hit-ratio curve). Smaller than working set → **thrashing** (hit ratio collapses).
- **TTL jitter** (`base ± random`) to avoid synchronized mass expiry (avalanche).
- Always set a **TTL backstop even with write-through** (catches out-of-band DB writes, lost invalidations).

**Hand-rolled LRU** = `HashMap<K, Node>` + **doubly-linked list** (head=MRU, tail=LRU). Map holds **node refs** → O(1) move-to-front. `LinkedHashMap(cap, 0.75f, true)` + override `removeEldestEntry` = LRU for free (not thread-safe).

---



## 4. Consistency & Invalidation

- Staleness is **inherent** (two copies of truth). Question is *how much to tolerate and how to bound it*.
- **Consistency spectrum**: strong (rarely cache these) · read-your-own-writes · eventual (default).
- **Assign consistency per data type / per access path** (e.g., product page = eventual; checkout = authoritative).

**The classic cache-aside race** (update cache after DB): a slow reader loads old value, writes it to cache *after* the writer updated → stale cache. → **delete, don't update**.

**Write ordering (cache-aside)**

- Prefer **update DB → delete cache**. Residual risk: delete fails/crash → stale until TTL.
- Delete-first → concurrent reader repopulates stale. Mitigation: **delayed double delete**.

**Invalidation propagation**

- **TTL** (backstop, eventual) · **explicit delete on write** (immediate, can fail) · **CDC** (Debezium → binlog/WAL → Kafka → invalidate; catches **out-of-band** writes) · **pub/sub** (broadcast invalidation to N local caches).
- **Versioning / CAS** to defeat stale-write races when you must update (not delete).

**Authoritative check on write path**: cache for *display*, but do an **atomic conditional write** at the money/stock-moving step (e.g., `UPDATE ... SET stock=stock-1 WHERE stock>=1`) — a fresh read alone does NOT prevent oversell.

---



## 5. Distributed Caching at Scale

- **Sharding** → memory + throughput. **Replication** → availability + read scaling. Combine: each shard = primary + replicas.

**Sharding algorithms**

- `hash(key) % N` — **fatal**: changing N remaps ~all keys → miss storm.
- **Consistent hashing** — key owned by first node **clockwise** on a ring; add/remove node remaps only **~1/N** keys.
  - **Virtual nodes**: (1) even load distribution, (2) failed node's load spreads across *many* survivors. (Cassandra, DynamoDB, Ketama.)
- **Hash-slot partitioning** — Redis Cluster (16,384 slots); explicit, controllable migration. (Flink key-groups = same idea.)

**Ring lookup**: `TreeMap<Integer,String>`; `ceilingEntry(hash(key))`, wrap to `firstEntry()` if null.

**Replication**

- **Async** (Redis default): low latency but a primary crash within replication lag **loses acked writes**; replicas serve slightly stale.
- Failover via Sentinel / Cluster (promote most in-sync replica).

**Multi-tier "near cache"**: L1 Caffeine (hottest keys) + L2 Redis (shared). L1 is hardest to keep fresh → **short TTL + pub/sub invalidation**.

**Hot key**: sharding does **not** help (one key → one shard). → local L1, key fan-out (`key#1..N`), read replicas.

---



## 6. Failure Modes & Defenses


| Failure                        | Cause                                          | Primary defenses                                                                                                |
| ------------------------------ | ---------------------------------------------- | --------------------------------------------------------------------------------------------------------------- |
| **Stampede / thundering herd** | Hot key expires → concurrent misses flood DB   | Request coalescing/single-flight, XFetch (early refresh), stale-while-revalidate, lock/lease                    |
| **Hot key**                    | One key ≫ traffic, one shard                   | Local L1, key fan-out, read replicas                                                                            |
| **Penetration**                | Requests for **non-existent** keys always miss | **Negative caching** (short TTL), **Bloom filter** (no false negatives → "definitely absent"), input validation |
| **Avalanche**                  | Many keys expire together / cache down         | TTL jitter, multi-tier, circuit breaker + load shedding, cache HA                                               |
| **Big keys**                   | One huge value / uneven dist                   | Split/chunk, avoid O(n) Redis ops, compress, monitor                                                            |


**Coalescing scope**: within JVM → Caffeine `LoadingCache` / `@Cacheable(sync=true)` (free). Fleet-wide → Redis `SET NX PX` lease / Redisson `RLock`, or XFetch. HTTP → Varnish / NGINX `proxy_cache_lock` / CDN collapse.

**Load shedding / limiting**: Resilience4j (Bulkhead, RateLimiter, CircuitBreaker), Netflix concurrency-limits (adaptive), Sentinel, Envoy/mesh.

**Cache down**: fail-open (bypass to DB + protect it) vs fail-closed (serve stale/degraded). Decide by "can the DB survive miss traffic?" Prioritize revenue paths (checkout) over browse.

---



## 7. Tooling & Selection


| Layer          | Tools                                  | Role                              |
| -------------- | -------------------------------------- | --------------------------------- |
| Client/browser | HTTP `Cache-Control`, `ETag`           | Free, closest                     |
| Edge/CDN       | CloudFront, Cloudflare, Fastly, Akamai | Static + cacheable responses, geo |
| In-process L1  | **Caffeine**, Guava, Ehcache           | Fastest, per-instance             |
| Distributed L2 | **Redis**, Memcached, Hazelcast/Ignite | Shared                            |


**Redis vs Memcached**


|                | Redis                                              | Memcached                                    |
| -------------- | -------------------------------------------------- | -------------------------------------------- |
| Data types     | Rich (hash, list, set, zset, streams, HLL)         | Simple KV blobs                              |
| Threading      | Single-threaded exec (per shard)                   | **Multi-threaded**                           |
| Persistence    | RDB + AOF                                          | None                                         |
| Replication/HA | Sentinel, Cluster                                  | None (client-side sharding)                  |
| Pick when      | Default; data structures, HA, persistence, pub/sub | Simple, huge, ephemeral KV at max throughput |


- **Caffeine** = W-TinyLFU, built-in single-flight, ideal L1.
- **Hazelcast/Ignite** = embeddable in-memory data grid (SQL + distributed compute) for JVM apps.
- **CDN** = cheapest, highest-leverage for cacheable user-facing content.
- **Rate limiter** = shared **atomic** counter (Redis `INCR`+`EXPIRE` / Lua), **never local** (else N× the limit).
- **Anti-pattern**: "just add Redis" where CDN or local cache fits better; single-layer when tiered wins.

---



## 8. Capstone Design Checklist

Run this for any "design caching for X" prompt:

1. **Clarify** scope, traffic, read/write mix, consistency bar per data type, regions.
2. **Layer** the stack: put each data type where its access + freshness + sharing needs fit.
3. **Immutable data** (video segments, versioned assets) → CDN, ~infinite TTL, no invalidation.
4. **Rarely-changing + read-heavy** (metadata) → cache-aside + LFU + long TTL(+jitter); invalidate/CDC for corrections.
5. **Per-user, expensive** (recs) → L2 keyed by user, precompute offline, warm on login, fallback to global.
6. **Frequent small writes** (progress) → Redis authoritative for reads, write-behind/throttled to DB; shared → read-your-own-writes across devices.
7. **Massive writes, tolerate loss** (counts/trending) → write-back, `INCR`/`ZINCRBY`/HLL, batch to DB (that batching *is* the DB protection).
8. **Failure & scale**: consistent hashing + vnodes; each shard primary + replicas (HA = replication + failover, say it explicitly); regional outage → failover + shed load; name top failure modes (hot key on release, avalanche) + defenses.

---



### One-liners to never get wrong

- Cache + DB writes are **not atomic**.
- **Frequency** (LFU/W-TinyLFU) = scan-resistant, not LRU.
- Bloom filters have **no false negatives** → trust "definitely absent."
- Global rate limit = **shared atomic counter**, never local.
- Prevent oversell with an **atomic conditional decrement**, not a fresh read.
- "HA" always means **replication + failover**.
- Always set a **TTL backstop**, even with write-through/invalidation.

