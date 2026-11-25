package com.example.vehicleregulationproject.optimization.internal.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sends the optimization request to Kafka – but only AFTER the job row has been committed.
 *
 * Why not send directly inside submit()? If we sent first and the DB commit then failed, the
 * worker would solve a job VROS does not know about. Waiting for the commit avoids that.
 * The opposite gap remains (commit OK, app crashes before sending -> job stuck in PENDING);
 * that "dual write" problem is solved properly with the transactional outbox in Phase 6.
 *
 * The record KEY is the scenario id: Kafka sends all records with the same key to the same
 * partition, so jobs of one scenario are processed in order.
 */
@Component
public class OptimizationRequestPublisher {

    private static final Logger log = LoggerFactory.getLogger(OptimizationRequestPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public OptimizationRequestPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                        ObjectMapper objectMapper,
                                        @Value("${vros.kafka.topics.requests}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    @TransactionalEventListener // default phase = AFTER_COMMIT
    public void publish(OptimizationRequestedMessage message) throws JsonProcessingException {
        String json = objectMapper.writeValueAsString(message);
        kafkaTemplate.send(topic, message.scenarioId().toString(), json)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Could not publish optimization job {}", message.jobId(), ex);
                    } else {
                        log.info("Published job {} to {}-{}@{}", message.jobId(), topic,
                                result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                    }
                });
    }
}
