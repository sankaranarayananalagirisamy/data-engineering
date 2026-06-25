# flink-hands-on — Flink Kafka sample job

A minimal Maven project for an Apache Flink streaming job that reads string
records from a Kafka topic and prints them. Built for hands-on learning.

## Stack

| Component         | Version    |
|-------------------|------------|
| Flink             | 1.20.0     |
| Kafka connector   | 3.3.0-1.20 |
| Java              | 11+        |
| Build tool        | Maven 3.6+ |

## Project layout

```
flink-hands-on/
├── pom.xml
└── src/main/
    ├── java/com/example/flink/KafkaToConsoleJob.java   # the job
    └── resources/log4j2.properties                     # logging config
```

## Key dependencies (in `pom.xml`)

- `flink-streaming-java` + `flink-clients` — Flink core (scope `provided`; the
  cluster already ships them, so they are not bundled into the jar).
- `flink-connector-kafka` — the Kafka source/sink connector (bundled into the
  fat jar, since clusters do not ship connectors by default).
- `log4j` — logging.

## Build

```bash
mvn clean package
```

This produces a runnable fat jar at `target/flink-kafka-job.jar`.

## Run

### On a Flink cluster

```bash
flink run target/flink-kafka-job.jar \
  --bootstrap-servers localhost:9092 \
  --topic input-topic \
  --group-id flink-hands-on
```

### Locally from your IDE

Run `KafkaToConsoleJob.main` directly. The `add-dependencies-for-IDEA` Maven
profile (auto-activated in IntelliJ) puts the `provided` Flink jars back on the
classpath so the job starts a local embedded cluster.

## Quick local Kafka for testing

```bash
# start a broker (e.g. via docker)
docker run -d --name kafka -p 9092:9092 apache/kafka:3.8.0

# create the topic
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
  --create --topic input-topic --bootstrap-server localhost:9092

# produce a few messages
docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh \
  --topic input-topic --bootstrap-server localhost:9092
```

Type lines into the producer; the running Flink job prints `Received: <line>`.

## Job arguments

| Argument              | Default          | Description                          |
|-----------------------|------------------|--------------------------------------|
| `--bootstrap-servers` | `localhost:9092` | Kafka broker list                    |
| `--topic`             | `input-topic`    | Topic to consume                     |
| `--group-id`          | `flink-hands-on` | Consumer group id                    |
