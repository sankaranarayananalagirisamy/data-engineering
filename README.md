# data-engineering

A personal monorepo for **data engineering / data architect learning and interview preparation**. It bundles hands-on coding sandboxes, framework deep-dives, a local data-platform stack, and a set of AI interviewer/candidate agents under one roof.

## High-level overview

| Area | Path | What it's for | Main tech |
|------|------|---------------|-----------|
| Interview practice | `interviewer-candidate/` | Mock senior data engineer interviews (system design, coding, role-play candidate) plus a question/problem bank | Cursor agents & skills, Python/Java problems |
| Language & API practice | `learning-code/` | Hands-on sandboxes to drill core Java, the Streams API, Flink basics, and Python fundamentals | Java 11 + Maven, Apache Flink, Python |
| Framework deep-dives | `learning-frameworks/` | Guided, tutor-style learning of data-processing frameworks with worked problems and a local platform stack | Apache Flink, Kafka, Avro, Docker / OpenMetadata |
| Study notes | this `README.md` | Running list of architecture/Flink topics to study | — |

## Repository layout

```
data-engineering/
├── interviewer-candidate/      # Interview simulation & prep
│   ├── .cursor/agents/         # senior-de-interviewer, senior-de-coding-interviewer, senior-de-candidate
│   ├── .cursor/skills/         # math-interview-tutor skill
│   └── coding_problems/        # DivingBoard, merge_range, etc.
│
├── learning-code/              # Language / API coding sandboxes
│   ├── java-hands-on/          # Core Java + Streams API exercises (Maven, JUnit 5, Log4j2)
│   ├── flink-hands-on/         # Intro Flink + Kafka + Avro streaming job
│   └── learning-python/        # Python basics: types, collections, threading, typing (submodule)
│
└── learning-frameworks/        # Framework-focused learning
    ├── flink-hands-on/          # Advanced Flink: IoT rolling averages, Avro, RocksDB, schema registry
    ├── docker-compose.yml       # Local OpenMetadata stack (MySQL, Elasticsearch, Airflow ingestion)
    ├── .cursor/rules/           # data-processing-tutor: diagnostic tutor style
    └── learning-summary-*.md/html  # Generated learning recaps
```

## What each area is used for

### `interviewer-candidate/` — interview simulation
Cursor agents that role-play a full senior data engineer interview loop:
- **senior-de-interviewer** — adaptive interviewer for architecture / system design, big data, and cloud.
- **senior-de-coding-interviewer** — coding & algorithms (DSA) round with a structured assessment.
- **senior-de-candidate** — role-plays a strong, bar-clearing candidate so you can practice *being* the interviewer.
- **math-interview-tutor** skill and a `coding_problems/` bank for practice questions.

### `learning-code/` — language and API drills
Small, runnable projects for building fluency:
- **java-hands-on** — Maven project (Java 11, JUnit 5, Commons Lang, Log4j2) covering the Streams API (basics, intermediate ops, reductions, lambdas) and algorithm problems.
- **flink-hands-on** — an introductory Apache Flink + Kafka job with an Avro-defined event schema.
- **learning-python** — Python fundamentals: numeric/string/binary types, built-in collections, threading, and typing.

### `learning-frameworks/` — framework deep-dives
Tutor-driven study of data-processing frameworks (guided by the `data-processing-tutor` rule):
- **flink-hands-on** — a more advanced Flink build (Flink 1.20, Kafka connector 3.3, `flink-avro` + Confluent schema registry, RocksDB state backend, shaded fat-jar) featuring an IoT-sensors rolling-average problem. See its own `README.md` for build/run details.
- **docker-compose.yml** — spins up an **OpenMetadata** data-catalog stack (MySQL, Elasticsearch, OpenMetadata server, Airflow-based ingestion) for exploring metadata, lineage, and ingestion.
- **learning-summary-flink-datastream-api** — generated study recaps (Markdown + HTML).

## Getting started

- **Java / Flink projects:** build with Maven from the project directory.

```bash
cd learning-code/java-hands-on        # or any *-hands-on project
mvn clean package
```

- **Flink framework project:** see `learning-frameworks/flink-hands-on/README.md` for build, run, and a quick local Kafka setup.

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

### Data architect
- Lambda vs. Kappa architecture debate
- Backfills
- Disaster recovery in data pipelines

### Flink
- Side outputs (tags, multiple streams)
- `allowLateness()` and downstream handling logic
- The stream interfaces and the common functions available on each
