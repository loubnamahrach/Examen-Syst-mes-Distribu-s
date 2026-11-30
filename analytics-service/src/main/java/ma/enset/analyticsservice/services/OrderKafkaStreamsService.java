package ma.enset.analyticsservice.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import ma.enset.analyticsservice.models.OrderAnalytics;
import ma.enset.analyticsservice.models.OrderEvent;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.kstream.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.time.Instant;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@Slf4j
public class OrderKafkaStreamsService {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    private static final String INPUT_TOPIC = "orders-topic";
    private KafkaStreams kafkaStreams;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Getter
    private final ConcurrentMap<String, OrderAnalytics> latestAnalytics = new ConcurrentHashMap<>();

    @PostConstruct
    public void startStream() {
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "order-analytics-stream");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass().getName());
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass().getName());

        StreamsBuilder builder = new StreamsBuilder();
        KStream<String, String> orderStream = builder.stream(INPUT_TOPIC, Consumed.with(Serdes.String(), Serdes.String()));

        // Fenêtrage temporel de 5 secondes (Tumbling Window de 5s)
        orderStream
                .map((key, jsonValue) -> {
                    try {
                        OrderEvent event = objectMapper.readValue(jsonValue, OrderEvent.class);
                        return new KeyValue<>("ORDERS", event.computeTotalAmount());
                    } catch (Exception e) {
                        return new KeyValue<>("ORDERS", 0.0);
                    }
                })
                .groupByKey(Grouped.with(Serdes.String(), Serdes.Double()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)))
                .aggregate(
                        () -> new double[]{0.0, 0.0}, // [count, totalAmount]
                        (key, amount, aggregate) -> new double[]{aggregate[0] + 1, aggregate[1] + amount},
                        Materialized.with(Serdes.String(), new CustomDoubleArraySerde())
                )
                .toStream()
                .foreach((windowedKey, agg) -> {
                    long count = (long) agg[0];
                    double total = agg[1];
                    double avg = count > 0 ? (total / count) : 0.0;

                    OrderAnalytics analytics = OrderAnalytics.builder()
                            .timestamp(Instant.now())
                            .orderCount(count)
                            .totalAmount(total)
                            .averageAmount(avg)
                            .windowDuration("5 seconds")
                            .build();

                    latestAnalytics.put("LATEST", analytics);
                    log.info("Kafka Streams [Fenetre 5s] -> Nombre commandes: {}, Total: {} DH", count, total);
                });

        try {
            kafkaStreams = new KafkaStreams(builder.build(), props);
            kafkaStreams.start();
            log.info("Kafka Streams Service started successfully.");
        } catch (Exception e) {
            log.warn("Could not start Kafka Streams (Kafka broker might be offline): {}", e.getMessage());
        }
    }

    @PreDestroy
    public void closeStream() {
        if (kafkaStreams != null) {
            kafkaStreams.close();
        }
    }
}
