package com.example.optimizationworker.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 7 Homework: "test message retry behavior". Runs a REAL Kafka broker inside the test
 * (@EmbeddedKafka), so no Docker is needed. The whole worker application starts against it.
 */
@SpringBootTest(properties = {
        "worker.retry.max-attempts=3",
        "worker.retry.backoff-ms=200"      // short wait between retries to keep the test fast
})
@EmbeddedKafka(partitions = 3,
        topics = {"vros.optimization.requests", "vros.optimization.acks",
                  "vros.optimization.solutions", "vros.optimization.requests.DLT",
                  "vros.optimization.progress"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class RetryAndDeadLetterTests {

    private static final String REQUESTS = "vros.optimization.requests";

    @Autowired KafkaTemplate<String, String> kafkaTemplate;
    @Autowired EmbeddedKafkaBroker broker;
    @Autowired OptimizationRequestListener listener;
    @Autowired ObjectMapper objectMapper;

    @Test
    void validRequestIsAcknowledgedAndSolved() throws Exception {
        UUID jobId = send(false);

        assertThat(awaitRecord("vros.optimization.acks", jobId).value()).contains("workerId");
        String solution = awaitRecord("vros.optimization.solutions", jobId).value();
        assertThat(solution).contains("\"status\":\"COMPLETED\"");
        assertThat(listener.attemptsFor(jobId)).isEqualTo(1);
    }

    @Test
    void failingRequestIsRetriedThenDeadLetteredAndReportedAsFailed() throws Exception {
        UUID jobId = send(true);

        ConsumerRecord<String, String> deadLetter = awaitRecord(REQUESTS + ".DLT", jobId);
        assertThat(deadLetter.headers().lastHeader("kafka_dlt-exception-message")).isNotNull();
        assertThat(listener.attemptsFor(jobId)).isEqualTo(3);   // 1 try + 2 retries

        String failure = awaitRecord("vros.optimization.solutions", jobId).value();
        assertThat(failure).contains("\"status\":\"FAILED\"").contains("Simulated failure");
    }

    private UUID send(boolean simulateFailure) throws Exception {
        UUID jobId = UUID.randomUUID();
        UUID scenarioId = UUID.randomUUID();
        var request = new OptimizationRequestedMessage(jobId, scenarioId, "test", Instant.now(),
                new OptimizationRequestedMessage.Location(47.16, 27.58),
                List.of(new OptimizationRequestedMessage.VehicleSpec(UUID.randomUUID(), "van", 100)),
                List.of(new OptimizationRequestedMessage.DeliverySpec(UUID.randomUUID(), UUID.randomUUID(), 47.17, 27.60, 10)),
                simulateFailure);
        kafkaTemplate.send(REQUESTS, scenarioId.toString(), objectMapper.writeValueAsString(request)).get();
        return jobId;
    }

    /** Reads a topic from the beginning until a record mentioning the job id shows up (max 30 s). */
    private ConsumerRecord<String, String> awaitRecord(String topic, UUID jobId) {
        Map<String, Object> props = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(props,
                new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            consumer.subscribe(List.of(topic));   // partitions get assigned during the first polls
            long deadline = System.currentTimeMillis() + 30_000;
            while (System.currentTimeMillis() < deadline) {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                    if (record.value() != null && record.value().contains(jobId.toString())) {
                        return record;
                    }
                }
            }
        }
        throw new AssertionError("No record for job " + jobId + " on " + topic + " within 30 s");
    }
}
