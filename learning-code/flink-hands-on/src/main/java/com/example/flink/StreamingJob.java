package com.example.flink;

import org.apache.flink.api.common.RuntimeExecutionMode;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.contrib.streaming.state.EmbeddedRocksDBStateBackend;
import org.apache.flink.runtime.state.storage.FileSystemCheckpointStorage;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Starter Flink job that wires up the common pieces used throughout the
 * exercises: RocksDB state backend, checkpointing, and the embedded local
 * web dashboard. Replace the body of {@link #buildPipeline} with whatever
 * exercise you are working on.
 */
public class StreamingJob {

    private static final Logger LOG = LoggerFactory.getLogger(StreamingJob.class);

    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.load();

        StreamExecutionEnvironment env = createEnvironment(config);
        buildPipeline(env, config);

        env.execute(config.get("flink.job.name", "flink-hands-on-job"));
    }

    private static StreamExecutionEnvironment createEnvironment(AppConfig config) {
        final StreamExecutionEnvironment env;
        if (config.getBoolean("flink.web.ui.enabled", true)) {
            Configuration conf = new Configuration();
            conf.setInteger("rest.port", config.getInt("flink.web.ui.port", 8081));
            // Local cluster with the web dashboard at http://localhost:<port>
            env = StreamExecutionEnvironment.createLocalEnvironmentWithWebUI(conf);
            LOG.info("Local web UI enabled on port {}", config.getInt("flink.web.ui.port", 8081));
        } else {
            env = StreamExecutionEnvironment.getExecutionEnvironment();
        }

        env.setParallelism(config.getInt("flink.parallelism.default", 2));

        if ("BATCH".equalsIgnoreCase(config.get("flink.execution.runtime-mode", "STREAMING"))) {
            env.setRuntimeMode(RuntimeExecutionMode.BATCH);
        }

        // RocksDB state backend with file-system checkpoint storage.
        if ("rocksdb".equalsIgnoreCase(config.get("flink.state.backend", "rocksdb"))) {
            EmbeddedRocksDBStateBackend rocksDb =
                    new EmbeddedRocksDBStateBackend(config.getBoolean("flink.state.backend.incremental", true));
            env.setStateBackend(rocksDb);
            LOG.info("Using RocksDB state backend (incremental={})",
                    config.getBoolean("flink.state.backend.incremental", true));
        }

        if (config.getBoolean("flink.checkpointing.enabled", true)) {
            long interval = config.getLong("flink.checkpointing.interval-ms", 60_000);
            env.enableCheckpointing(interval);
            env.getCheckpointConfig().setMinPauseBetweenCheckpoints(
                    config.getLong("flink.checkpointing.min-pause-ms", 30_000));
            env.getCheckpointConfig().setCheckpointTimeout(
                    config.getLong("flink.checkpointing.timeout-ms", 600_000));
            env.getCheckpointConfig().setCheckpointStorage(
                    new FileSystemCheckpointStorage(config.get("flink.state.checkpoints.dir", "file:///tmp/flink-checkpoints")));
            LOG.info("Checkpointing enabled every {} ms", interval);
        }

        return env;
    }

    /**
     * Placeholder pipeline. Swap this out per exercise (Kafka source, JDBC sink,
     * SQL/Table API, Avro deserialization, etc.).
     */
    private static void buildPipeline(StreamExecutionEnvironment env, AppConfig config) {
        DataStream<String> source = env.fromElements(
                "hello", "flink", "hands", "on", "rocksdb", "kafka", "clickhouse");

        source.map(String::toUpperCase)
                .name("uppercase")
                .print()
                .name("stdout-sink");
    }
}
