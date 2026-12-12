# data-engineering

A personal monorepo for **data engineering / data architect learning and interview preparation**. It bundles hands-on coding sandboxes, framework deep-dives, a local data-platform stack, study notes, and AI interviewer/candidate agents under one roof.

## High-level overview


| Area                    | Path                     | What it's for                                                                        | Main tech                                             |
| ----------------------- | ------------------------ | ------------------------------------------------------------------------------------ | ----------------------------------------------------- |
| Interview practice      | `interviewer-candidate/` | Mock senior DE interviews (system design, coding, role-play candidate)               | Cursor agents & skills                                |
| Language & API practice | `learning-code/`         | Sandboxes for Java (streams, concurrency, bit ops) and Python                        | Java 11 + Maven, Python                               |
| Framework deep-dives    | `learning-frameworks/`   | Guided learning of data-processing and config frameworks, plus a local catalog stack | Apache Flink, Kafka, Avro, CUE, Docker / OpenMetadata |
| Study plan              | `learning.md`            | GOLD/SILVER/BRONZE interview prep plan with time estimates                           | —                                                     |
| Cheatsheets             | `learning-summary/`      | Interview-oriented recaps of topics already studied                                  | Markdown                                              |




## Repository layout

```
data-engineering/
├── interviewer-candidate/      # Interview simulation & prep
│   ├── .cursor/agents/         # senior-de-interviewer, senior-de-coding-interviewer, senior-de-candidate
│   └── .cursor/skills/         # math-interview-tutor, senior-backend-ai-interviewer
│
├── learning-code/              # Language / API coding sandboxes
│   ├── java-hands-on/          # Streams, concurrency, bit manipulation, algorithm problems
│   └── learning-python/        # Python basics + S3 / SeaweedFS client
│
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



### `interviewer-candidate/` — interview simulation

Cursor agents that role-play a full senior data engineer interview loop:

- **senior-de-interviewer** — adaptive interviewer for architecture / system design, big data, and cloud.
- **senior-de-coding-interviewer** — coding & algorithms (DSA) round with a structured assessment.
- **senior-de-candidate** — role-plays a strong, bar-clearing candidate so you can practice *being* the interviewer.
- **math-interview-tutor** — guided math practice.
- **senior-backend-ai-interviewer** — backend / AI-flavored interview practice.



### `learning-code/` — language and API drills

Small, runnable projects for building fluency:

- **java-hands-on** — Maven project (Java 11, JUnit 5, Log4j2) covering:
  - Streams API (basics, intermediate ops, reductions, collectors, lambdas)
  - Concurrency (lost-update, visibility, parallel sum)
  - Bit manipulation
  - Algorithm problems (e.g. `DivingBoard`)
- **learning-python** — Python fundamentals (numeric/string/binary types, collections, threading, typing) plus an S3 client aimed at SeaweedFS.



### `learning-frameworks/` — framework deep-dives

- **flink-hands-on** — Flink 1.20 + Kafka connector, `flink-avro` + Confluent schema registry, RocksDB state backend, shaded fat-jar; IoT-sensors rolling-average problem. See its own `README.md` for build/run details.
- **cue-lang** — runnable CUE examples (basics → constraints → definitions → YAML validation → config generation). See `learning-frameworks/cue-lang/README.md`.
- **docker-compose.yml** — **OpenMetadata** data-catalog stack (MySQL, Elasticsearch, OpenMetadata server, Airflow-based ingestion) for metadata, lineage, and ingestion.



### `learning-summary/` — cheatsheets

- `learning-summary-flink-datastream-api.md`
- `learning-summary-java-streams-api.md`
- `cue-lang-schemas-cheatsheet.md`
- `caching-distributed-microservices-cheatsheet.md`
- `llm-usage-and-evaluation-cheatsheet.md`



### `learning.md` — interview prep plan

Prioritized study plan for a Java backend / data-engineering architect role (GOLD → SILVER → BRONZE, with hour estimates). Start there for sequencing; use this README for where the code lives.

## Getting started

- **Java / Flink projects:** build with Maven from the project directory.

```bash
cd learning-code/java-hands-on        # or learning-frameworks/flink-hands-on
mvn clean package
```

- **Flink framework project:** see `learning-frameworks/flink-hands-on/README.md` for build, run, and a quick local Kafka setup.
- **CUE examples:** install the `cue` [CLI](https://cuelang.org/docs/install/), then see `learning-frameworks/cue-lang/README.md`.

```bash
cd learning-frameworks/cue-lang/examples/01-basics
cue eval 01-hello.cue
```

- **OpenMetadata stack:**

```bash
cd learning-frameworks
docker compose up -d                  # UI at http://localhost:8585
```

- **Python basics:**

```bash
cd learning-code/learning-python
python -m src.basics.typing_demo      # run any module under src/basics
```



## Study backlog

Full plan: `[learning.md](learning.md)`.

### Data architect

- Lambda vs. Kappa architecture debate
- Backfills
- Disaster recovery in data pipelines



### Flink

- Side outputs (tags, multiple streams)
- `allowLateness()` and downstream handling logic
- The stream interfaces and the common functions available on each

