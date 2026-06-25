package com.example.flink.problems;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;

import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;
import org.apache.avro.generic.GenericRecord;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.serialization.DeserializationSchema;
import org.apache.flink.api.common.serialization.SerializationSchema;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.api.java.tuple.Tuple3;
import org.apache.flink.api.java.utils.ParameterTool;
import org.apache.flink.avro.generated.SensorRollingAverage;
import org.apache.flink.connector.base.DeliveryGuarantee;
import org.apache.flink.connector.kafka.sink.KafkaRecordSerializationSchema;
import org.apache.flink.connector.kafka.sink.KafkaSink;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.connector.kafka.source.reader.deserializer.KafkaRecordDeserializationSchema;
import org.apache.flink.formats.avro.registry.confluent.ConfluentRegistryAvroDeserializationSchema;
import org.apache.flink.formats.avro.registry.confluent.ConfluentRegistryAvroSerializationSchema;
import org.apache.flink.formats.avro.registry.confluent.ConfluentSchemaRegistryCoder;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.util.TimeUtils;
import org.apache.kafka.common.config.ConfigException;
import org.apache.kafka.common.metrics.Sensor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *  [medium] IoT fleet — per-sensor rolling averages with stragglers
 *  A fleet of 200k temperature sensors emits (sensorId, tempC, eventTs) over a 4-partition Kafka topic. 
 *  Some sensors are on cellular links and upload up to 90s late; a few sensors go silent for minutes at a time. 
 *  Emit a per-sensor 1-minute average temperature in event time.
 *  No window may stall because one sensor partition went quiet, and stragglers within 90s must still be counted.
 
CREATE TABLE iot_gen (
  sensorId  STRING,
  tempC     DOUBLE,
  eventTs   TIMESTAMP(3)
) WITH (
  'connector' = 'faker',
  'rows-per-second' = '2000',
  'fields.sensorId.expression' = 'sensor-#{number.numberBetween ''1'',''200001''}',
  'fields.tempC.expression'    = '#{number.randomDouble ''1'',''-10'',''45''}',
  'fields.eventTs.expression'  = '#{date.past ''90'',''SECONDS''}'
);


CREATE TABLE iot_kafka_avro (
  sensorId  STRING NOT NULL,
  tempC     DOUBLE NOT NULL,
  eventTs   TIMESTAMP(3) NOT NULL
) WITH (
  'connector' = 'kafka',
  'topic' = 'flink.poc.sensors',
  'properties.bootstrap.servers' = 'broker:29092',

  -- key stays a plain string (sensor id) -> drives partitioning, not registered
  'key.format' = 'raw',
  'key.fields' = 'sensorId',

  -- value serialized as Confluent-framed Avro; schema auto-registered
  'value.format' = 'avro-confluent',
  'value.avro-confluent.url' = 'http://schema-registry:8089'
);

INSERT INTO iot_kafka_avro SELECT * FROM iot_gen limit 10000;

 */
public class IotSensorsRollingAverage {
    private static final String CONFIG_FILE = "/problems/iot-sensors/iot-sensors-app.properties";
    private static final String READER_SCHEMA = "/problems/iot-sensors/iot-sensors.avsc";
    private static final String WRITER_SCHEMA = "/problems/iot-sensors/iot-sensors-rolling-average.avsc";
    private static final Logger LOG = LoggerFactory.getLogger(IotSensorsRollingAverage.class);

    public static void main(String[] args) throws Exception {
        ParameterTool config;
        try (InputStream stream = IotSensorsRollingAverage.class.getResourceAsStream(CONFIG_FILE)) {
            config = ParameterTool.fromPropertiesFile(stream);
        } catch (IOException e) {
            LOG.error("Error reading config file {}", CONFIG_FILE, e);
            return;
        }
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment(config.getConfiguration());
        KafkaSource<GenericRecord> source = getSource(config);
        KafkaSink<GenericRecord> sink = getSink(config);
        
        Duration outOfOrderWaitDuration = TimeUtils.parseDuration(config.getRequired("app.iot.watermark.max-out-of-orderness"));
        Duration idlenessDuration = TimeUtils.parseDuration(config.getRequired("app.iot.watermark.idleness"));

        WatermarkStrategy<GenericRecord> wm = WatermarkStrategy.<GenericRecord>forBoundedOutOfOrderness(outOfOrderWaitDuration)
                                                                .withTimestampAssigner((rec, timestamp) -> (Long)rec.get("eventTs"))
                                                                .withIdleness(idlenessDuration);

        DataStream<GenericRecord> ds = env.fromSource(source, wm, "iot-sensors-source");
        
        env.execute(IotSensorsRollingAverage.class.getSimpleName());
    }

    private static KafkaSource<SensorRollingAverage> getSource(ParameterTool config) {
      Schema schema = null;
      try (InputStream in = IotSensorsRollingAverage.class.getResourceAsStream(READER_SCHEMA)) {
        schema = new Schema.Parser().parse(in);
      } catch (IOException e) {
        LOG.error("Error reading input schema, {}", READER_SCHEMA, e);
        throw new ConfigException("Error reading input schema file");
      }
      
      DeserializationSchema<GenericRecord> avro = ConfluentRegistryAvroDeserializationSchema.forGeneric(schema, config.getRequired("app.kafka.schema.registry.url"));
      KafkaSource<GenericRecord> source = KafkaSource.<GenericRecord>builder()
                                                .setBootstrapServers(config.getRequired("app.kafka.bootstrap.servers"))
                                                .setTopics(config.getRequired("app.kafka.source.topic"))
                                                .setGroupId("flink-poc-sensors-rollup")
                                                .setStartingOffsets(OffsetsInitializer.earliest())
                                                .setValueOnlyDeserializer(avro)
                                                .build();
      return source;
    }

    private static KafkaSink<GenericRecord> getSink(ParameterTool config) {
      Schema schema = null;
      try (InputStream in = IotSensorsRollingAverage.class.getResourceAsStream(WRITER_SCHEMA)) {
        schema = new Schema.Parser().parse(in);
      } catch (IOException e) {
        LOG.error("Error reading output schema, {}", WRITER_SCHEMA, e);
        throw new ConfigException("Error reading writer schema file");
      }

      KafkaRecordSerializationSchema<GenericRecord> serializationSchema = KafkaRecordSerializationSchema.<GenericRecord>builder()
                                                                                              .setTopic(config.getRequired("app.kafka.sink.topic"))
                                                                                              .setValueSerializationSchema(ConfluentRegistryAvroSerializationSchema.forGeneric(
                                                                                                config.getRequired("app.kafka.source.topic") + "-value",
                                                                                                schema, 
                                                                                                config.getRequired("app.kafka.schema.registry.url")))
                                                                                              .build();

      KafkaSink<GenericRecord> sink = KafkaSink.<GenericRecord>builder()
                                                        .setBootstrapServers(config.getRequired("app.kafka.bootstrap.servers"))
                                                        .setDeliveryGuarantee(DeliveryGuarantee.AT_LEAST_ONCE)
                                                        .setRecordSerializer(serializationSchema)
                                                        .build();
      return sink;
    }
}

