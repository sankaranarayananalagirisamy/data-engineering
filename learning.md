# Interview Preparation Learning Plan

**Target role:** Java Backend Engineer / R&D Architect (Data Engineering & Data Products)

**Study cadence assumption:** 2 hrs/day × 6 days/week = **12 hrs/week (~48 hrs/month)**

## How to read this

- **Priority tiers (learning ROI):**
  - GOLD — maximum interview ROI; study first, go deep
  - SILVER — strong ROI; solid coverage expected
  - BRONZE — least ROI but good to know / breadth signal
- **Time estimates** are approximate *learn + practice* hours for interview readiness (understand the concept, work examples, be able to discuss/whiteboard it). They are not "become an expert" estimates.
- A rough weekly translation: `12 hrs/week`, so a **~24 hr** topic ≈ 2 weeks of study.

---

## Time Summary by Section

| Section                   |    GOLD |  SILVER | BRONZE | Total (hrs) | ~Weeks @12h/wk |
| ------------------------- | ------: | ------: | -----: | ----------: | -------------: |
| 1. Java & JVM             |      48 |      26 |     12 |          86 |           ~7.2 |
| 2. Data Engineering       |      46 |      30 |     12 |          88 |           ~7.3 |
| 3. Design & Architecture  |      40 |      26 |      8 |          74 |           ~6.2 |
| 4. Cloud & Infrastructure |      16 |      22 |     10 |          48 |           ~4.0 |
| 5. AI/ML Data Platforms   |      18 |      16 |      8 |          42 |           ~3.5 |
| 6. STAR Stories           |      18 |       4 |      0 |          22 |           ~1.8 |
| **Total**                 | **186** | **124** | **50** |     **360** |  **~30 weeks** |

> GOLD-only path ≈ **186 hrs (~15.5 weeks / ~3.5 months)**.
> GOLD + SILVER ≈ **310 hrs (~26 weeks / ~6 months)**.

---

## 1. Everything Java & JVM Related

### GOLD (~48 hrs)
| Topic                                                                                                 | Est. hrs |
| ----------------------------------------------------------------------------------------------------- | -------: |
| Concurrency I: `ExecutorService`, thread pools & sizing, `CompletableFuture`                          |        8 |
| Concurrency II: `synchronized`, `volatile`, `Atomic*`, Java Memory Model (happens-before, visibility) |        8 |
| Concurrency III: deadlock/livelock/starvation, `Lock`/`ReentrantLock`/`ReadWriteLock`                 |        5 |
| JVM memory model (heap/stack/metaspace) + GC algorithms (G1, ZGC, Shenandoah)                         |        7 |
| Memory leak diagnosis, `OutOfMemoryError` types                                                       |        4 |
| Modern Java (8→21+): lambdas, records, sealed classes, pattern matching, switch expressions, `var`    |        5 |
| Stream pipeline mechanics + `Collectors` (grouping, partitioning, teeing), `reduce` vs `collect`      |        5 |
| `HashMap` + `ConcurrentHashMap` internals                                                             |        3 |
| Spring Core (IoC, DI, bean lifecycle, AOP) + Spring Boot essentials                                   |        3 |

### SILVER (~26 hrs)
| Topic                                                                            | Est. hrs |
| -------------------------------------------------------------------------------- | -------: |
| Spring Data / JPA / Hibernate (entity lifecycle, N+1, lazy vs eager, caching)    |        5 |
| `equals()`/`hashCode()`/`compareTo()` contracts, immutability                    |        2 |
| OOP mastery: inheritance vs composition, interfaces vs abstract classes          |        2 |
| Generics: bounded types, wildcards, type erasure, PECS                           |        3 |
| Exceptions: checked vs unchecked, try-with-resources, custom exceptions          |        2 |
| `BlockingQueue`, producer-consumer, `CountDownLatch`/`CyclicBarrier`/`Semaphore` |        3 |
| Virtual threads & structured concurrency (Loom, JDK 21+)                         |        3 |
| GC tuning, GC logs, heap dumps, profiling (JFR, async-profiler, VisualVM)        |        3 |
| REST API design, validation, exception handling                                  |        2 |
| Testing: JUnit 5, Mockito, Testcontainers                                        |        1 |

### BRONZE (~12 hrs)
| Topic                                                                                         | Est. hrs |
| --------------------------------------------------------------------------------------------- | -------: |
| Bit manipulation: bitwise ops, masks, shifts, two's complement, common tricks                 |        4 |
| `Optional` idioms & anti-patterns; parallel streams pitfalls                                  |        2 |
| JIT compilation, escape analysis                                                              |        2 |
| Class loading & classloaders, JMH benchmarking                                                |        2 |
| `TreeMap`/`LinkedHashMap` (LRU), `ArrayDeque`, `CopyOnWriteArrayList`; fail-fast vs fail-safe |        2 |

---

## 2. Data Engineering Frameworks & Concepts

### GOLD (~46 hrs)
| Topic                                                                                          | Est. hrs |
| ---------------------------------------------------------------------------------------------- | -------: |
| Kafka deep dive: partitions, offsets, consumer groups, rebalancing, ISR, retention, compaction |        8 |
| Delivery semantics: at-least/exactly-once, idempotent & transactional producers                |        3 |
| CDC: Debezium, log-based vs query-based                                                        |        4 |
| Spark architecture (driver/executor), RDD vs DataFrame vs Dataset, Catalyst                    |        6 |
| Spark internals: shuffles, partitioning, broadcast joins, data skew handling, caching          |        6 |
| Windowing (tumbling/sliding/session), watermarks, late data                                    |        4 |
| File formats: Parquet/ORC/Avro — row vs columnar, compression                                  |        3 |
| Table formats: Iceberg / Delta Lake / Hudi (ACID, time travel, schema & partition evolution)   |        5 |
| Data lake vs warehouse vs lakehouse                                                            |        2 |
| Dimensional modeling (star/snowflake) + Slowly Changing Dimensions (Type 1/2/3) + Medallion    |        5 |

### SILVER (~30 hrs)
| Topic | Est. hrs |
| --- | ---: |
| Airflow: DAGs, scheduling, backfills, idempotency, retries, sensors, SLAs | 5 |
| Spark Structured Streaming (micro-batch, state stores) | 3 |
| Flink (event time, checkpointing, savepoints) or Kafka Streams | 4 |
| Schema registry & Avro, Kafka Connect | 3 |
| Warehouses: Snowflake/BigQuery/Redshift (architecture, partitioning, clustering) | 3 |
| Partitioning, bucketing, Z-ordering, indexing | 2 |
| NoSQL families: key-value, document, wide-column (Cassandra/HBase) | 3 |
| dbt for ELT transformation | 2 |
| Data contracts & schema evolution/compatibility | 2 |
| Data quality frameworks (Great Expectations, Deequ) | 1 |
| Data lineage & cataloging (DataHub, Amundsen, Atlan); data observability | 1 |
| Data governance framework — DAMA-DMBOK knowledge areas | 1 |

### BRONZE (~12 hrs)
| Topic | Est. hrs |
| --- | ---: |
| Message queues vs event streaming (RabbitMQ vs Kafka vs Pulsar) | 2 |
| Kinesis specifics | 2 |
| MapReduce concepts, Hive | 2 |
| Dagster / Prefect (asset-based, data-aware scheduling) | 2 |
| Object storage internals (S3/GCS/ADLS) | 1 |
| Normalization vs denormalization; Data Vault (awareness) | 1 |
| PII handling, masking, GDPR/CCPA; MDM; RBAC/access policies | 2 |

---

## 3. Design & Architecture

### GOLD (~40 hrs)
| Topic | Est. hrs |
| --- | ---: |
| CAP theorem, PACELC, consistency models (strong/eventual/causal) | 3 |
| Partitioning/sharding, consistent hashing, replication, quorums | 4 |
| Idempotency, exactly-once challenges | 2 |
| Scalability, load balancing, caching strategies (cache-aside, write-through, eviction, Redis) | 4 |
| Message-driven & event-driven architecture | 3 |
| Lambda vs Kappa architecture | 3 |
| Batch vs streaming tradeoffs (latency/cost/freshness) | 2 |
| Designing CDC pipelines & ingestion frameworks | 4 |
| Data Mesh: 4 principles (domain ownership, data as a product, self-serve platform, federated computational governance); fit vs overkill | 4 |
| Data Products: characteristics (DATSIS), data-product thinking, SLAs/contracts as interface | 4 |
| SOLID at architecture level, DRY/KISS tradeoffs | 2 |
| Tradeoff articulation, Architecture Decision Records (ADRs) | 2 |
| Non-functional requirements (SLA/SLO/SLI), back-of-envelope estimation | 3 |

### SILVER (~26 hrs)
| Topic | Est. hrs |
| --- | ---: |
| Consensus (Raft/Paxos conceptual), leader election | 3 |
| Distributed transactions, 2PC, Saga pattern | 3 |
| API design (REST/gRPC/GraphQL), pagination, versioning | 3 |
| Resilience: circuit breakers, retries, bulkheads, timeouts, backpressure | 3 |
| Microservices vs monolith, API gateway | 2 |
| Data mesh vs lakehouse vs centralized warehouse (tradeoffs) | 3 |
| Feature stores, real-time analytics, multi-tenant data platforms | 3 |
| Cost/performance/freshness tradeoff reasoning | 2 |
| GoF patterns (real use) + Domain-Driven Design (bounded contexts, aggregates) | 2 |
| Event sourcing & CQRS | 1 |
| Build vs buy, technology selection frameworks; capacity planning | 1 |

### BRONZE (~8 hrs)
| Topic | Est. hrs |
| --- | ---: |
| Logical/vector clocks, clock skew | 2 |
| Rate limiting/throttling internals | 2 |
| Clean/hexagonal architecture | 2 |
| Extra system-design drills / edge cases | 2 |

---

## 4. Cloud & Infrastructure

### GOLD (~16 hrs)
| Topic | Est. hrs |
| --- | ---: |
| AWS data services: EMR, Glue, Athena, Redshift, Kinesis, MSK | 8 |
| S3 (storage classes, lifecycle, consistency) + IAM basics | 4 |
| Observability: metrics/logs/traces (Prometheus, Grafana, ELK, OpenTelemetry), alerting, SLOs | 4 |

### SILVER (~22 hrs)
| Topic | Est. hrs |
| --- | ---: |
| Kubernetes: pods, deployments, services, scaling, ConfigMaps/Secrets | 5 |
| Docker: images, layers, multi-stage builds | 3 |
| CI/CD pipelines for data workloads (Jenkins/GitHub Actions/GitLab CI) | 3 |
| Terraform (state, modules, providers) | 3 |
| AWS compute: Lambda, ECS/EKS, EC2 | 3 |
| VPC/networking basics, security groups | 2 |
| Cost optimization / FinOps for data platforms | 2 |
| Secrets management (Vault, KMS), encryption at rest/in transit | 1 |

### BRONZE (~10 hrs)
| Topic | Est. hrs |
| --- | ---: |
| GCP/Azure equivalents (Dataflow, BigQuery, Dataproc / Synapse, ADF) | 4 |
| Helm, K8s operators | 2 |
| GitOps concepts | 1 |
| Authn/Authz (OAuth2, JWT, SSO) | 2 |
| Network security deep-dive; on-call/incident tooling | 1 |

---

## 5. AI/ML Data Platforms & Pipelines

### GOLD (~18 hrs)
| Topic | Est. hrs |
| --- | ---: |
| ML lifecycle (data→train→serve→monitor) & where data engineering fits | 4 |
| Feature engineering pipelines | 4 |
| Embeddings & vector databases (pgvector, Pinecone, Milvus, Weaviate) | 5 |
| RAG data pipelines: chunking, indexing, semantic search | 5 |

### SILVER (~16 hrs)
| Topic | Est. hrs |
| --- | ---: |
| Feature stores (Feast/Tecton): online vs offline, point-in-time correctness | 4 |
| Training/serving skew, data drift, concept drift | 3 |
| Model registry, versioning, experiment tracking (MLflow) | 3 |
| Model serving patterns (batch/real-time/streaming inference) | 3 |
| LLM data plumbing: context pipelines, evaluation datasets | 2 |
| Streaming features for real-time ML | 1 |

### BRONZE (~8 hrs)
| Topic | Est. hrs |
| --- | ---: |
| CI/CD for ML, reproducibility | 2 |
| Fine-tuning vs RAG tradeoffs (conceptual) | 2 |
| Distributed training data pipelines | 2 |
| Data labeling workflows, GPU considerations | 2 |

---

## 6. STAR Stories (Behavioral / Leadership)

> Prepare 2–3 quantified stories each, structured Situation → Task → Action → Result.
> All GOLD — behavioral rounds are often the deciding factor for architect roles.

### GOLD (~18 hrs)
| Topic | Est. hrs |
| --- | ---: |
| Leading Migrations — legacy→cloud, warehouse→lakehouse; zero-downtime, rollback, stakeholder mgmt | 4 |
| Resolving Prod Incidents — pipeline failure/data corruption; RCA, mitigation, postmortem, prevention | 4 |
| Influencing Without Authority — driving tool/standard adoption, aligning conflicting stakeholders | 3 |
| Mentoring — growing engineers, review culture, best-practice guilds | 3 |
| Making a Big Architectural Bet — foundational tech/design choice; de-risking & measuring outcome | 4 |

### SILVER (~4 hrs)
| Topic | Est. hrs |
| --- | ---: |
| Cross-cutting: disagreement with leadership, a failure & lesson, tech debt vs delivery, scaling under growth | 4 |

---

## Suggested Sequencing (GOLD-first)

1. **Weeks 1–7:** Java & JVM GOLD (concurrency, JVM/GC, streams, collections, Spring core)
2. **Weeks 8–11:** Data Engineering GOLD (Kafka, Spark internals, table formats, modeling)
3. **Weeks 12–14:** Design & Architecture GOLD (distributed systems, Data Mesh/Products, tradeoffs)
4. **Weeks 15–16:** Cloud GOLD + AI/ML GOLD (AWS data services, vector DBs, RAG)
5. **Ongoing / parallel:** STAR stories — draft early, refine weekly (they don't need contiguous blocks)
6. **Weeks 17+:** Loop back through SILVER tiers by section, then BRONZE for breadth

> Tip: interleave 15–20 min/day of behavioral-story drafting alongside technical study so it never becomes a last-minute scramble.

## Job Posting - Skills Needed
1. [Full Stack](https://careers.caterpillar.com/en/jobs/r0000356686/senior-software-engineer-java-full-stack/)
2. [Data Engineer](https://careers.caterpillar.com/en/jobs/r0000332856/senior-software-engineer-data-engineering/)