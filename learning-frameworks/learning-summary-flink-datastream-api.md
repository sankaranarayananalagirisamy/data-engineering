# Flink DataStream API — Learning Summary

> Source: agent transcript [Flink DataStream API tutoring](ed8abb97-0f38-483b-a211-6bba4027773b) · Level: early-intermediate (data-architect interview prep)
>
> Scope: This summary covers **Module A — The DataStream Mental Model** and **Module B — Time & Watermarks** only (as requested). The full learning path had 7 planned modules; the rest are listed below for context but not summarized here.

## Learning Path Overview

```mermaid
flowchart LR
    M1["Module A:<br/>DataStream mental model"] --> M2["Module B:<br/>Time & watermarks"]
    M2 -. "not in scope" .-> M3["Module 3:<br/>State & ProcessFunction"]
    M3 -.-> M4["Module 4:<br/>Windows deep-dive"]
    M4 -.-> M5["Module 5:<br/>Joins & enrichment"]
    M5 -.-> M6["Module 6:<br/>Sources/sinks + exactly-once"]
    M6 -.-> M7["Module 7:<br/>Operational / architect layer"]
```

| # | Module | Key takeaway |
|---|--------|--------------|
| A | The DataStream Mental Model | A job is a dataflow graph; the *type* of stream you hold (`DataStream` / `KeyedStream` / `WindowedStream` / `ConnectedStreams`) dictates what operations and state are legal, and `keyBy` is the expensive shuffle that unlocks keyed state. |
| B | Time & Watermarks | Event time gives correctness/replayability; a watermark is a *heuristic promise* (`max ts − bound`) that drives all event-time firing, is combined by **min** at every input, and must be generated near the source. |

---

## Module A: The DataStream Mental Model

### Summary

Intuition first: a Flink DataStream program is **not** a loop that processes records. It is a *description of a dataflow graph* built once in `main()`, then run forever as a long-lived distributed pipeline. Nothing actually executes until `env.execute(...)` — the lambdas you write run later, distributed and repeatedly, on TaskManagers.

Every job has four layers:

```text
Environment   →   Source   →   Transformations   →   Sink
(the runtime)     (ingest)      (your logic)         (output)
```

The single most important idea: **a `DataStream` changes *type* as you transform it, and what operations are legal depends on which type you currently hold.** This is effectively a small state machine, and it is really a disguised lesson about **data locality and distribution**:

- **`DataStream<T>`** — plain unkeyed stream. Legal: `map`, `flatMap`, `filter`, `union`, `connect`. *Cannot* use keyed state or keyed windows (only the rare non-parallel `windowAll`).
- **`KeyedStream<T, K>`** — produced by `keyBy`. This is *the unlock*: keyed state and keyed windows become legal. All records with the same key are guaranteed to be processed by the same parallel subtask.
- **`WindowedStream` / `AllWindowedStream`** — produced by `.window(...)` / `.windowAll(...)`. Only window aggregations are legal here.
- **`ConnectedStreams<A, B>`** — produced by `connect`. Two differently-typed streams flowing into one operator that can hold state across both.

`keyBy(k)` means "shuffle the data so all records with key `k` land on the same machine" — identical in spirit to a SQL `GROUP BY` shuffle or a Kafka partition key. Because co-location is required for any aggregation/join/dedup, **all state in Flink is keyed state**: it belongs to a key and lives on whichever subtask owns that key.

**Data architect lens (where interviews are won):**

- **Key choice = partitioning strategy = scalability + skew.** A hot key (e.g. 80% of traffic on one `userId`) bottlenecks a single subtask no matter how many you add. Fixes: pre-aggregate, salt the key, or two-phase aggregation.
- **Max parallelism is a permanent decision.** It defines the number of **key groups** (the unit Flink uses to redistribute keyed state on rescale). Actual parallelism can change anytime via savepoint/restore, but it can never exceed max parallelism, and max parallelism itself is **immutable** for a given state — changing it makes existing savepoints unrestorable.
- **`keyBy` is a network shuffle = your most expensive operation**, analogous to minimizing joins/exchanges in a query plan.

### Diagram

```mermaid
flowchart TD
    A["DataStream&lt;T&gt;<br/>map / flatMap / filter / union / connect"] -->|"keyBy(k)<br/>(hash partition + network shuffle)"| B["KeyedStream&lt;T,K&gt;<br/>keyed state + keyed windows unlocked"]
    B -->|"window(assigner)"| C["WindowedStream&lt;T,K,W&gt;"]
    C -->|"sum / reduce / aggregate / process"| D["DataStream&lt;R&gt;"]
    A -->|"windowAll(assigner)"| E["AllWindowedStream&lt;T,W&gt;<br/>parallelism = 1 (scaling cliff)"]
    A -->|"connect(other)"| F["ConnectedStreams&lt;A,B&gt;"]
```

### Code Examples

Original concept (recap) — the pivot line of the taught job, where `keyBy` co-locates words so a running per-word sum has somewhere to live:

```java
// flink-hands-on: source → flatMap → keyBy → window → sum
.keyBy(in -> in.f0, Types.STRING)
.window(TumblingEventTimeWindows.of(Duration.ofSeconds(10)))
.sum(1)
.print();
```

New example (added) — the **two-phase / salted global total** pattern, which keeps the heavy aggregation distributed and only shuffles tiny partials to the single convergence point:

```java
// Goal: one global running revenue across ALL products, without a parallelism-1 funnel.
DataStream<Order> orders = /* source at parallelism N */;

final int SALT = 16; // manufacture parallelism for the single logical "global" group

orders
    // PHASE 1 — distribute work across SALT buckets (associative+commutative => safe)
    .keyBy(o -> Math.floorMod(o.productId.hashCode(), SALT))
    .window(TumblingEventTimeWindows.of(Duration.ofSeconds(5)))
    .aggregate(new SumRevenue())          // emits SALT small partials per window
    // PHASE 2 — merge only the partials (tiny volume) into the global total
    .windowAll(TumblingEventTimeWindows.of(Duration.ofSeconds(5)))
    .reduce(Double::sum)
    .print();
```

### Q&A (from the conversation)

- **Q: Can `window(...)` only be called on a `KeyedStream`?**
  **A:** `window(...)` — yes (keyed windows, one window instance per key per subtask, scales). Windowing *in general* — no: `windowAll(...)` exists on a plain `DataStream`, but it produces an `AllWindowedStream` at **parallelism 1** (all records funnel to one subtask). So "keyed windowing requires `keyBy`; without it you only have non-parallel global windowing." `keyBy(constant)` is *not* a scaling fix — it recreates the single-subtask funnel behind a keyed API.

- **Q: Why is `keyBy` mandatory before `.window(...).sum(1)`, and what is the scaling danger when you also need a global total?**
  **A:** Per-`productId` revenue is `KeyedStream` work (`keyBy(e -> e.productId)`). The global total is the danger: a single "running accumulator updated on every input" is *logically* correct but *physically* a funnel — every event must reach the one operator instance at parallelism 1. Fix: the global stage consumes **partials** from phase 1, not raw events.

- **Q: Besides two-phase aggregation, is there another distributed way to compute a global result?**
  **A:** There is essentially one mechanism — **partial aggregation + a mergeable combine** — and it only works when the aggregate is **associative + commutative (a monoid)**. Everything else is a different *topology* of that idea: (1) two-phase local→global, (2) **salting** a single logical aggregate (`keyBy(hash % N)`), (3) multi-level aggregation trees for extreme fan-in, (4) **mergeable sketches** for non-additive metrics (HyperLogLog for distinct count, t-digest/KLL for quantiles, Count-Min for frequencies), (5) Flink SQL's automatic local-global aggregation. Non-mergeable functions (exact median, "last value in arrival order") cannot be fully distributed — approximate (sketch) or funnel. *Not* alternatives: Flink `Accumulator`s (job metrics only), `keyBy(constant)` (funnel), broadcast state (wrong direction — it distributes, not collects).

- **Q: If the source already runs at parallelism N, can I compute a running total without a shuffle?**
  **A:** You can eliminate the *raw-event* shuffle but not the tiny final convergence point. Apply a local pre-aggregator **without `keyBy`, at the same parallelism N** — Flink uses `forward` partitioning and **chains** it into the source task (same thread, no serialization, no network). Each subtask keeps its own local running total. The catch: a true running total emits on every record, so you must **throttle/mini-batch** partial emission (every X ms or K records, or as deltas). Use **operator state** (`CheckpointedFunction` + `ListState`) for fault tolerance since keyed state is unavailable; on rescale the `ListState` redistributes round-robin and you re-add (safe because `sum` is a monoid). To avoid even the final merge, expose per-subtask partials via metrics (Prometheus sums them) or an external store.

- **Q: What am I trading by flushing partials every 500 ms instead of per event, and when is it acceptable?**
  **A:** You trade **latency/freshness** (visibility of updates) for reduced shuffle volume — accuracy is unaffected (the total is still exact once partials arrive). Acceptable for latency-tolerant tallies like **election vote counts**. Unacceptable when reacting to the exact instant a value crosses a threshold: fraud/risk limits, circuit breakers, real-time bidding budgets, trading limits, alerting — there per-event freshness *is* the product.

### Practice Problems

1. `[easy]` You have `DataStream<SensorReading>`. Write the call that turns it into a `KeyedStream` keyed by `sensorId`, and state one operation that becomes legal only *after* that call.
2. `[medium]` A job keys orders by `country`; 70% come from one country. Describe the exact symptom in the Flink UI and give two distinct fixes.
3. `[hard]` You must emit the **exact median** transaction amount across all events continuously. Explain why this cannot be fully distributed the way `SUM` can, and describe the most scalable *approximate* alternative.
4. `[hard]` Design a global distinct-user count over a high-volume click stream at parallelism N that performs **no raw-event shuffle**. Name the partitioning strategy, the per-subtask state, the data structure used, and what crosses the network.

<details>
<summary>Solutions</summary>

1. `DataStream<SensorReading> keyed = readings.keyBy(r -> r.sensorId);` After `keyBy`, keyed state (e.g. `ValueState`) and keyed windows (`.window(...)`) become legal — they were illegal on the plain `DataStream`.
2. Symptom: one subtask shows **backpressure** (high busy %, growing state/lag) while peers idle. Fixes: (a) **salt** the key (`keyBy(country + (hash % N))`) then a second stage merges per-country partials; (b) **local pre-aggregation / combine** before the shuffle so the hot key carries far less volume across the network. (Two-phase aggregation is the unifying idea behind both.)
3. Exact median requires seeing *all* values together to find the middle one — it is **not associative/commutative**, so partial medians cannot be merged into a global median. `SUM` is a monoid (partials combine in any order), median is not. Scalable approximate alternative: a **mergeable quantile sketch** (t-digest or KLL) per subtask, merging sketches instead of raw data — distributable and bounded-memory at the cost of small error.
4. `keyBy(hash % N)` (or chained local agg at parallelism N for zero shuffle of raw events) → each subtask maintains a **HyperLogLog** register (operator state, checkpointed). Only the small HLL sketches cross the network to a final merge stage that unions registers and reports the estimated cardinality. Raw click events never shuffle; HLL is mergeable so the global estimate is exact-of-the-approximation regardless of ordering.

</details>

---

## Module B: Time & Watermarks

### Summary

Intuition first: in streaming, "when did this happen?" is ambiguous because the network **reorders and delays** events (a phone in a tunnel uploads 30 s late). Flink offers three clocks:

| Clock | Meaning | Deterministic on replay? |
|-------|---------|--------------------------|
| **Event time** | When the event actually occurred (a timestamp in the data) | ✅ Yes — same result every replay |
| **Processing time** | Wall-clock of the machine when the operator sees it | ❌ No |
| **Ingestion time** | Wall-clock when it entered Flink (rare) | ❌ No |

> **Event time = correctness & reproducibility. Processing time = lowest latency & simplicity.** That tension is the whole module.

A window `[10:00:00, 10:00:10)` must decide when it is safe to close: wait forever (no result) vs fire instantly (miss stragglers). The principled answer is the **watermark**:

> A **watermark** `W(t)` is an assertion flowing *inside* the stream that says: "I believe I will not see any more events with timestamp ≤ t."

Three things to internalize:

1. **A watermark is a heuristic promise, not a fact.** Events past it are **late** and dropped by default (silently!).
2. **Watermarks trigger event-time work.** An event-time window `[start, end)` fires when **watermark ≥ end − 1ms**. Watermarks are the heartbeat of all event-time computation.
3. **Watermarks take the minimum at merge points.** An operator with multiple input channels sets its watermark to the **min** across inputs (it can only promise "≤ t" if *every* upstream has). Repeated min ⇒ **global event time = the slowest non-idle partition**.

**Dissecting the taught code:**

```java
WatermarkStrategy<Tuple3<String,Integer,Long>> wm =
    WatermarkStrategy.<Tuple3<String,Integer,Long>>forBoundedOutOfOrderness(Duration.ofSeconds(2))
        .withTimestampAssigner((event, ts) -> event.f2 * 1000)
        .withIdleness(Duration.ofSeconds(5));
```

- **`forBoundedOutOfOrderness(2s)`** → `watermark = (max ts seen) − 2s − 1ms`. The 2 s is your bet on how out-of-order the stream is.
- **`.withTimestampAssigner(... f2 * 1000)`** → Flink requires **milliseconds since epoch**; `f2` is epoch *seconds*, so `*1000` is mandatory (forgetting it puts every timestamp near 1970).
- **`.withIdleness(5s)`** → if an input is silent 5 s, mark it idle and exclude it from the min so others can advance. Note: `socketTextStream` is **parallelism 1** (single channel) so this is dormant here; it becomes essential with a multi-partition Kafka source.

**Late-data toolkit** (escalating): (1) **drop** (default, lossy, silent); (2) **`allowedLateness(L)`** — keep window state longer so late events re-fire and update the result; (3) **`sideOutputLateData(tag)`** — route too-late events to a separate auditable stream (production-grade).

**Data architect lens:**

- **`boundedOutOfOrderness` is a latency ↔ completeness dial.** Set it from the observed lateness distribution (e.g. p99 of `processing_time − event_time`). There is no universally correct value.
- **Generate watermarks as close to the source as possible** (per Kafka partition). Generating after a shuffle is a classic silent correctness bug.
- **Event time makes pipelines replayable** — reprocess last month's log → byte-identical results (backfills, kappa architecture, DR).
- **Idle sources are a reliability hazard** — a quiet partition freezes the watermark ("windows stopped firing in prod").

### Diagram

```mermaid
flowchart TD
    subgraph SUB["One source subtask reading splits"]
        P0["P0 split WM gen<br/>10:00:30"] --> MIN1["min, skip idle"]
        P1["P1 split WM gen<br/>10:00:05"] --> MIN1
        P2["P2 split WM gen<br/>(idle)"] --> MIN1
    end
    MIN1 -->|"emits 10:00:05"| DOWN["Downstream operator<br/>(multi input channels)"]
    S1["subtask 1 WM 10:00:12"] --> DOWN
    S2["subtask 2 WM 10:00:09"] --> DOWN
    DOWN -->|"min across inputs = 10:00:05"| FIRE{"watermark &ge; window.end &minus; 1ms?"}
    FIRE -->|yes| EMIT["fire window / event-time timers"]
    FIRE -->|no| WAIT["keep waiting (stragglers may arrive)"]
```

### Code Examples

Original concept (recap) — handling late data on the windowed job with allowed lateness + a side output, plus pulling the late stream off:

```java
OutputTag<Tuple3<String,Integer,Long>> lateTag =
    new OutputTag<Tuple3<String,Integer,Long>>("late-events") {}; // trailing {} is REQUIRED

SingleOutputStreamOperator<Tuple3<String,Integer,Long>> counts =
    ds.flatMap(fmFunc)
      .assignTimestampsAndWatermarks(wm)
      .keyBy(in -> in.f0, Types.STRING)
      .window(TumblingEventTimeWindows.of(Duration.ofSeconds(10)))
      .allowedLateness(Duration.ofSeconds(40)) // re-fire for stragglers
      .sideOutputLateData(lateTag)             // anything later than B+L lands here
      .sum(1);

counts.print();
counts.getSideOutput(lateTag).print();         // in prod: write to Kafka/DB for reconciliation
```

New example (added) — the **general** side-output / dead-letter routing pattern in a `ProcessFunction` (one operator, three differently-typed streams, no extra shuffle):

```java
OutputTag<String> dlqTag    = new OutputTag<String>("dead-letter") {}; // raw bad lines
OutputTag<Txn>    reviewTag = new OutputTag<Txn>("fraud-review") {};   // typed events

SingleOutputStreamOperator<Txn> valid = rawStream.process(
    new ProcessFunction<String, Txn>() {
        @Override
        public void processElement(String line, Context ctx, Collector<Txn> out) {
            Txn t = TxnParser.tryParse(line);
            if (t == null) {                 // unparseable / missing fields
                ctx.output(dlqTag, line);    // -> dead letter, AUDITABLE (not a log line)
                return;
            }
            if (t.amount > 10_000) {
                ctx.output(reviewTag, t);    // -> fraud review queue
            }
            out.collect(t);                  // -> main happy path
        }
    });

valid.getSideOutput(dlqTag).sinkTo(deadLetterKafka);
valid.getSideOutput(reviewTag).sinkTo(reviewQueue);
```

### Q&A (from the conversation)

- **Q: Window `[10:00:00, 10:00:10)`, `boundedOutOfOrderness = 2s`, max event ts seen = `10:00:11`. Has it fired?**
  **A:** No. Watermark = `10:00:11 − 2s − 1ms = 10:00:08.999`; the window fires when watermark ≥ `end − 1ms = 10:00:09.999`. Since `08.999 < 09.999`, it is still waiting for possible stragglers.

- **Q: Why must watermarks be generated near the source, and what breaks if assigned after `keyBy`?**
  **A:** Because of the **min-across-inputs** rule combined with **per-partition** event-time progress. Per-partition at the source: a fast partition (~10:00:30) and a slow one (~10:00:05) are tracked separately, the min (~10:00:05) flows downstream, and the slow partition's events stay on-time. After a shuffle/`keyBy` the partitions are interleaved: the generator sees max ~10:00:30, computes ~10:00:28, and the slow partition's valid 10:00:05 events look 23 s late and get dropped. Assigning after `keyBy` also (a) explodes apparent out-of-orderness, forcing a bigger bound/latency, and (b) loses per-partition idleness. It still "runs" — just silently less correct.

- **Q: Is the watermark computed per record or periodically?**
  **A:** Two styles. **Periodic** (your `forBoundedOutOfOrderness`): every record's `onEvent` only updates the max timestamp; the watermark is emitted on a timer controlled by `pipeline.auto-watermark-interval` (**default 200 ms**) — so ~5 watermarks/sec, not one per record. **Punctuated**: `onEvent` emits in response to special marker records (rare). The 200 ms interval is itself a latency-vs-overhead dial.

- **Q: For p50 lateness 1 s but p99 45 s, how do you publish hourly counts without silently losing the p99 stragglers?**
  **A:** Two clean designs (and don't conflate the knobs — `boundedOutOfOrderness` delays the *first* fire; `allowedLateness` keeps state to *re-fire*; `sideOutputLateData` catches whatever is later than `B + L`):
  - **Design A (wait once):** `boundedOutOfOrderness(45s)` + side output. Simple, single fire, but *every* result delayed ~45 s — fine for hourly counts.
  - **Design B (fire fast, correct later):** `boundedOutOfOrderness(5s)` + `allowedLateness(40s)` + side output. Early result quickly, re-fires as stragglers arrive, side-outputs the rest. Lower latency but the **sink must handle upserts**.

- **Q: Explain side outputs with a practical example, and what must the sink support for Design B?**
  **A:** Re-fired updates require an **upsert / idempotent sink** keyed by (window, key) so a corrected count overwrites the earlier one. A side output is a secondary, independently-typed stream from one operator — the canonical **dead-letter / routing** pattern (valid → main, malformed → DLQ, high-value → review). It beats three `filter`s (which re-read the stream and can't capture unparseable records) and beats logging (which is invisible/unrecoverable). It also lets each branch have a different type.

- **Q: For a Kafka source — one watermark per partition, or one global watermark via min of partitions?**
  **A:** A **hierarchical minimum**, not a single global object. (1) **Per split/partition**: each gets its own generator and tracked watermark. (2) **Per source subtask**: a watermark multiplexer takes the **min** of its splits (excluding idle ones) and emits one watermark stream. (3) **At every downstream operator**: min again across all input channels. Net effect: global event time = the slowest non-idle partition — which is exactly why one stuck partition freezes everything and why `withIdleness` exists.

### Practice Problems

1. `[easy]` A window ends at `10:05:00.000` and `boundedOutOfOrderness = 3s`. What is the largest event timestamp that must have been seen for the window to fire?
2. `[medium]` Your Kafka source has 4 partitions; one is a low-traffic config-update partition that often goes silent for minutes. Windows downstream stop firing. Explain the mechanism and the one-line fix, plus its risk.
3. `[medium]` Distinguish `boundedOutOfOrderness`, `allowedLateness`, and `sideOutputLateData` by stating, for each, *which moment in a window's lifecycle* it governs.
4. `[hard]` You set `pipeline.auto-watermark-interval` to 5 ms hoping for "more accurate" results. Explain what you actually changed, what you did *not* change, and the likely downside at high throughput.

<details>
<summary>Solutions</summary>

1. Window fires when `watermark ≥ end − 1ms = 10:04:59.999`, and `watermark = maxTs − 3s − 1ms`. So `maxTs − 3000ms − 1ms ≥ 10:04:59.999` ⇒ `maxTs ≥ 10:05:03.000`. The largest seen event timestamp must be at least `10:05:03.000`.
2. The silent partition's per-split watermark stops advancing; because every operator takes the **min** across inputs, the whole job's watermark freezes at that partition's last value, so no window's `watermark ≥ end−1ms` condition is ever met. Fix: `.withIdleness(Duration.ofSeconds(N))` so the idle split is excluded from the min. Risk: if that partition later resurrects with genuinely old events, they may now be considered late and dropped.
3. `boundedOutOfOrderness` governs **when the window first fires** (how long it waits before emitting). `allowedLateness` governs **how long after firing the window state is retained** so late events re-fire/update it. `sideOutputLateData` governs **where events later than `bound + allowedLateness` go** instead of being silently dropped.
4. You changed how *often the periodic watermark is emitted* (every 5 ms instead of 200 ms), making window firing slightly fresher. You did **not** change the watermark *value/formula* (still `maxTs − bound`) — accuracy/completeness is unchanged. Downside: at high throughput you generate ~40× more watermark records flowing through the whole graph, adding overhead/CPU and network for marginal latency benefit.

</details>

---

## Key Concepts Glossary

| Term | Meaning |
|------|---------|
| DataStream graph | The job is a dataflow graph built in `main()`; executes only at `env.execute()`, distributed and long-lived. |
| `KeyedStream` | Result of `keyBy`; the only place keyed state and keyed windows are legal; same key → same subtask. |
| `keyBy` | Hash-partition + network **shuffle**; the most expensive operation; equivalent to a SQL `GROUP BY` shuffle. |
| Key group / max parallelism | Max parallelism = number of key groups (unit of keyed-state redistribution on rescale); **immutable** for given state. |
| `windowAll` | Global window on a plain `DataStream` at **parallelism 1** — a scaling cliff. |
| Monoid (associative + commutative) | Property required to distribute an aggregate; enables partial-then-merge (powers `AggregateFunction.merge()`). |
| Two-phase / salting | Distribute heavy aggregation, then merge small partials; salting (`keyBy(hash % N)`) manufactures parallelism for a single logical group. |
| Mergeable sketch | Data structure (HyperLogLog, t-digest/KLL, Count-Min) that distributes *approximate* non-additive metrics. |
| Operator state / `CheckpointedFunction` | Non-keyed state (e.g. `ListState`) for chained pre-aggregators; redistributed round-robin on rescale. |
| Event time | Timestamp inside the data; deterministic and replayable. |
| Processing time | Machine wall-clock; lowest latency, non-deterministic. |
| Watermark | Heuristic promise "no more events ≤ t"; fires event-time work; combined by **min** at inputs. |
| `boundedOutOfOrderness(B)` | `watermark = maxTs − B − 1ms`; latency ↔ completeness dial; delays first fire by B. |
| `withIdleness` | Excludes a silent split/channel from the min so event time can still advance. |
| `allowedLateness(L)` | Retains window state after firing so late events re-fire/update the result. |
| `sideOutputLateData` / `OutputTag` | Routes too-late (or classified) records to a separate, independently-typed, auditable stream. |
| Periodic vs punctuated watermarks | Periodic emits on a timer (`auto-watermark-interval`, default 200 ms); punctuated emits on marker records. |
| Upsert / idempotent sink | Required when windows re-fire so corrected results overwrite rather than double-count. |

## Further Practice / Next Steps

- **Module 3: State & ProcessFunction** (next in the path) — `ValueState`/`ListState`/`MapState`, timers, hand-built dedup and sessionization; understand where `.sum(1)`'s partial sum physically lives and what a checkpoint does to it.
- **Module 4: Windows deep-dive** — `aggregate` vs `process`, incremental aggregation, session windows, custom triggers, `allowedLateness` internals.
- **Module 6: Sources/sinks + exactly-once** — wire the per-partition watermark and side-output ideas into a real Kafka source; two-phase-commit delivery guarantees.
- **Hands-on upgrade for the current job:** replace the `System.out.println` drop of malformed lines in `SplitSentenceFunction` with a DLQ side output (no silent data loss).
