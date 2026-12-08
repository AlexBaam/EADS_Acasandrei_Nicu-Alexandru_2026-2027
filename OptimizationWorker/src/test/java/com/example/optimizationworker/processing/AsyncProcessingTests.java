package com.example.optimizationworker.processing;

import com.example.optimizationworker.messaging.OptimizationRequestedMessage;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 7 Advanced: background solving on a limited thread pool.
 * Each job is slowed down to ~1.5 s (simulated-delay-ms) so that jobs overlap in time.
 * With pool-size = 2 and 4 jobs we expect:
 *   - the listener acknowledges job 2 while job 1 is still being solved (it is not blocked)
 *   - at most 2 jobs are ever solved at the same moment, and 2 really do run in parallel
 *   - all 4 are completed, and progress events are published while solving
 */
@SpringBootTest(properties = {
        "worker.async.pool-size=2",
        "worker.async.max-waiting=0",
        "worker.solver.simulated-delay-ms=1500"
})
@EmbeddedKafka(partitions = 3,
        topics = {"vros.optimization.requests", "vros.optimization.acks",
                  "vros.optimization.solutions", "vros.optimization.requests.DLT",
                  "vros.optimization.progress"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class AsyncProcessingTests {

    @Autowired KafkaTemplate<String, String> kafkaTemplate;
    @Autowired EmbeddedKafkaBroker broker;
    @Autowired ObjectMapper objectMapper;
    @Autowired WorkerStats stats;

    @Test
    void solvesInBackgroundWithinThePoolLimit() throws Exception {
        List<UUID> jobs = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            jobs.add(send());
        }

        for (UUID job : jobs) {
            assertThat(awaitRecord("vros.optimization.solutions", job).value()).contains("\"status\":\"COMPLETED\"");
        }

        // job 2 was acknowledged BEFORE job 1's solution was published: the listener was free
        long ackOfSecond = awaitRecord("vros.optimization.acks", jobs.get(1)).timestamp();
        long solutionOfFirst = awaitRecord("vros.optimization.solutions", jobs.get(0)).timestamp();
        assertThat(ackOfSecond).isLessThan(solutionOfFirst);

        // the pool limit holds, and the work really ran in parallel
        assertThat(stats.peakRunning()).isEqualTo(2);
        long deadline = System.currentTimeMillis() + 2_000;   // the counter is updated right after publishing
        while (stats.completedCount() < 4 && System.currentTimeMillis() < deadline) {
            Thread.sleep(50);
        }
        assertThat(stats.completedCount()).isEqualTo(4);

        assertThat(awaitRecord("vros.optimization.progress", jobs.get(0)).value()).contains("\"stage\":\"STARTED\"");
    }

    private UUID send() throws Exception {
        UUID jobId = UUID.randomUUID();
        var request = new OptimizationRequestedMessage(jobId, UUID.randomUUID(), "async-test", Instant.now(),
                new OptimizationRequestedMessage.Location(47.16, 27.58),
                List.of(new OptimizationRequestedMessage.VehicleSpec(UUID.randomUUID(), "van", 100)),
                List.of(new OptimizationRequestedMessage.DeliverySpec(UUID.randomUUID(), UUID.randomUUID(), 47.17, 27.60, 10),
                        new OptimizationRequestedMessage.DeliverySpec(UUID.randomUUID(), UUID.randomUUID(), 47.18, 27.61, 10),
                        new OptimizationRequestedMessage.DeliverySpec(UUID.randomUUID(), UUID.randomUUID(), 47.15, 27.57, 10)),
                false);
        // same key for all: they land on ONE partition, consumed in order by one consumer
        kafkaTemplate.send("vros.optimization.requests", "same-key", objectMapper.writeValueAsString(request)).get();
        return jobId;
    }

    /** First record on the topic that mentions the job id (reads from the beginning, max 30 s). */
    private ConsumerRecord<String, String> awaitRecord(String topic, UUID jobId) {
        Map<String, Object> props = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(props,
                new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            consumer.subscribe(List.of(topic));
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
