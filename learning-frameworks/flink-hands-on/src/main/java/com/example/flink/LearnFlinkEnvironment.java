package com.example.flink;

import java.time.Duration;

import org.apache.flink.api.common.RuntimeExecutionMode;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.functions.FlatMapFunction;
import org.apache.flink.api.common.typeinfo.Types;
import org.apache.flink.api.java.tuple.Tuple2;
import org.apache.flink.api.java.tuple.Tuple3;
import org.apache.flink.configuration.CheckpointingOptions;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.configuration.CoreOptions;
import org.apache.flink.configuration.ExecutionOptions;
import org.apache.flink.configuration.PipelineOptions;
import org.apache.flink.configuration.RestartStrategyOptions;
import org.apache.flink.configuration.StateBackendOptions;
import org.apache.flink.core.execution.CheckpointingMode;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.api.windowing.assigners.TumblingEventTimeWindows;
import org.apache.flink.streaming.api.windowing.assigners.TumblingProcessingTimeWindows;
import org.apache.flink.util.Collector;

/**
 * Minimal Flink job that consumes string records from a Kafka topic and prints
 * them to the TaskManager stdout.
 *
 * <p>Configuration is taken from command-line / job arguments so the same jar
 * works against any broker:
 *
 * <pre>
 *   --bootstrap-servers localhost:9092
 *   --topic            input-topic
 *   --group-id         flink-hands-on   (optional, defaults below)
 * </pre>
 */
public class LearnFlinkEnvironment {

    public static void main(String[] args) {
        try {
            socketStreamExample();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void socketStreamExample() throws Exception {
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        configureEnvironvment(env);

        WatermarkStrategy<Tuple3<String, Integer, Long>> wm = WatermarkStrategy.<Tuple3<String, Integer, Long>>forBoundedOutOfOrderness(Duration.ofSeconds(2))
                                                                .withTimestampAssigner((event, timestamp) -> event.f2 * 1000)
                                                                .withIdleness(Duration.ofSeconds(5));

        DataStream<String> ds = env.socketTextStream("127.0.0.1", 9999);
        SplitSentenceFunction fmFunc = new SplitSentenceFunction();
        ds.flatMap(fmFunc)
            .assignTimestampsAndWatermarks(wm)    
            .keyBy(in -> in.f0, Types.STRING)
            .window(TumblingEventTimeWindows.of(Duration.ofSeconds(10)))
            .sum(1)
            .print();

        env.execute("socker stream pipeline");
        
    } 

    public static class SplitSentenceFunction implements FlatMapFunction<String, Tuple3<String, Integer, Long>> {

        @Override
        public void flatMap(String line, Collector<Tuple3<String, Integer, Long>> out) throws Exception {
            if (line.isBlank()) {
                System.out.println("Skipping Empty line");   
            } else {
                String[] valArr = line.split("\\s+");
                if (valArr.length < 2) {
                    System.out.printf("Skipping Invalid input: %s%n", line);
                } else {
                    Long time = 0l;
                    try {
                        time = Long.valueOf(valArr[0].trim());
                        for (int i = 1; i < valArr.length; i++) {
                            String word = valArr[i].replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
                            out.collect(Tuple3.of(word, 1,time));
                        }
                    } catch(NumberFormatException e) {
                        System.out.printf("Skipping line %s due to invalid time %s%n",line, valArr[0]);
                    }
                }
            }
        }
    }

    private static void countWordsExample() throws Exception {
         /**
        * The first starting point to flink jobs is execution environment. 
        * Execution environment is the context on which the flink job runs.
        * execution is where we set the parallelism, checkpoint config to the flink
        */   
       StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
       configureEnvironvment(env);
    
       final String sentence = "Once upon a time, a tiny seed slept deep under the dark, warm soil. " + 
            "While the other seeds were eager to push through the dirt, this little seed felt afraid of the wide, unknown world above. " + 
            "What if the sun is too hot? What if the wind is too strong? the seed whispered to itself. " +
            "A wise old oak tree, whose roots stretched far down into the ground, overheard the seed. " +
            "The tree gently whispered, Do not fear the storms, little one. It is the rain that quenches your thirst, and the wind that makes your roots grow strong. "+ 
            "Embrace the unknown, for that is how you bloom. Taking the tree’s advice to heart, the little seed gathered all its courage and stretched a tiny green shoot upward. " +
            "It broke through the dark soil, felt the warmth of the sun, and began to grow into a beautiful flower.";
        DataStream<String> ds = env.fromData(sentence);
        ds.flatMap((String sen, Collector<Tuple2<String, Integer>> out) -> {
            for (String word : sen.split("\\s+")) {
                word = word.replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
                out.collect(Tuple2.of(word,1));
            }
        }, Types.TUPLE(Types.STRING, Types.INT))
        .keyBy(in -> in.f0, Types.STRING)
        .sum(1)
        .print();
        
        env.execute("split sentence");
    }

    private static void configureEnvironvment(StreamExecutionEnvironment env) {
        Configuration cfg = new Configuration();
        cfg.set(PipelineOptions.NAME, "learning-flink");
        cfg.set(PipelineOptions.MAX_PARALLELISM, 64);

        cfg.set(CheckpointingOptions.CHECKPOINTING_INTERVAL, Duration.ofMillis(60_000L));
        cfg.set(CheckpointingOptions.CHECKPOINTING_TIMEOUT, Duration.ofMillis(30_000));
        cfg.set(CheckpointingOptions.MAX_CONCURRENT_CHECKPOINTS, 1);
        cfg.set(CheckpointingOptions.MAX_RETAINED_CHECKPOINTS, 2);
        cfg.set(CheckpointingOptions.CHECKPOINTING_CONSISTENCY_MODE, CheckpointingMode.AT_LEAST_ONCE);
        cfg.set(CheckpointingOptions.CHECKPOINT_STORAGE, "filesystem");
        cfg.set(CheckpointingOptions.CHECKPOINTS_DIRECTORY, "file:///C:/Users/sankaraa/work/tmp/checkpoints");
        cfg.set(CheckpointingOptions.SAVEPOINT_DIRECTORY, "file:///C:/Users/sankaraa/work/tmp/savepoints");
        cfg.set(CheckpointingOptions.ENABLE_CHECKPOINTS_AFTER_TASKS_FINISH, true);

        cfg.set(RestartStrategyOptions.RESTART_STRATEGY, "fixed-delay");
        cfg.set(RestartStrategyOptions.RESTART_STRATEGY_FIXED_DELAY_ATTEMPTS, 3);
        cfg.set(RestartStrategyOptions.RESTART_STRATEGY_FIXED_DELAY_DELAY, Duration.ofMillis(60_000L));

        cfg.set(StateBackendOptions.STATE_BACKEND, "hashmap");
        cfg.set(ExecutionOptions.RUNTIME_MODE, RuntimeExecutionMode.STREAMING);
        cfg.set(CoreOptions.DEFAULT_PARALLELISM, 4);
        
        env.configure(cfg);
    }
}
