# data-engineering

A personal monorepo for **data engineering / data architect learning and interview preparation**. It bundles framework deep-dives, a local data-platform stack, and study notes.

## High-level overview

| Area | Path | What it's for | Main tech |
|------|------|---------------|-----------|
| Framework deep-dives | `learning-frameworks/` | Guided learning of data-processing and config frameworks, plus a local catalog stack | Apache Flink, Kafka, Avro, CUE, Docker / OpenMetadata |
| Study plan | `learning.md` | GOLD/SILVER/BRONZE interview prep plan with time estimates | — |
| Cheatsheets | `learning-summary/` | Interview-oriented recaps of topics already studied | Markdown |

## Repository layout

```
data-engineering/
├── learning-frameworks/        # Framework-focused learning
│   ├── flink-hands-on/         # Flink: IoT rolling averages, Avro, RocksDB, schema registry
│   ├── cue-lang/               # CUE: unification, constraints, validation, generation
│   └── docker-compose.yml      # Local OpenMetadata stack (MySQL, Elasticsearch, Airflow ingestion)
│
├── learning-summary/          # Cheatsheets and generated recaps
├── learning.md                # Interview prep plan (GOLD / SILVER / BRONZE)
└── README.md                  # This file
```

## What each area is used for

### `learning-frameworks/` — framework deep-dives
- **flink-hands-on** — Flink 1.20 + Kafka connector, `flink-avro` + Confluent schema registry, RocksDB state backend, shaded fat-jar; IoT-sensors rolling-average problem. See its own `README.md` for build/run details.
- **cue-lang** — runnable CUE examples (basics → constraints → definitions → YAML validation → config generation). See `learning-frameworks/cue-lang/README.md`.
- **docker-compose.yml** — **OpenMetadata** data-catalog stack (MySQL, Elasticsearch, OpenMetadata server, Airflow-based ingestion) for metadata, lineage, and ingestion.

### `learning-summary/` — cheatsheets
- `learning-summary-flink-datastream-api.md`
- `cue-lang-schemas-cheatsheet.md`
- `caching-distributed-microservices-cheatsheet.md`
- `llm-usage-and-evaluation-cheatsheet.md`

### `learning.md` — interview prep plan
Prioritized study plan for a Java backend / data-engineering architect role (GOLD → SILVER → BRONZE, with hour estimates). Start there for sequencing; use this README for where the code lives.

## Getting started

- **Flink framework project:** see `learning-frameworks/flink-hands-on/README.md` for build, run, and a quick local Kafka setup.

```bash
cd learning-frameworks/flink-hands-on
mvn clean package
```

- **CUE examples:** install the [`cue` CLI](https://cuelang.org/docs/install/), then see `learning-frameworks/cue-lang/README.md`.

```bash
cd learning-frameworks/cue-lang/examples/01-basics
cue eval 01-hello.cue
```

- **OpenMetadata stack:**

```bash
cd learning-frameworks
docker compose up -d                  # UI at http://localhost:8585
```

## Study backlog

Full plan: [`learning.md`](learning.md).

### Data architect
- Lambda vs. Kappa architecture debate
- Backfills
- Disaster recovery in data pipelines

### Flink
- Side outputs (tags, multiple streams)
- `allowLateness()` and downstream handling logic
- The stream interfaces and the common functions available on each
