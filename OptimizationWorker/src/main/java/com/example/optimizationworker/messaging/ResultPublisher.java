package com.example.optimizationworker.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Sends acks and solutions back to VROS.
 *
 * send(...).get(...) WAITS until Kafka has stored the message. If sending fails, the exception
 * reaches the listener -> the error handler retries the whole request. Without waiting, the
 * request's offset could be committed while the solution was never written: the result would
 * be lost. This is "at-least-once" delivery: in the worst case VROS gets a duplicate, which it
 * ignores (its handlers are idempotent) – but it never misses a result.
 */
@Component
public class ResultPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String acksTopic;
    private final String solutionsTopic;

    public ResultPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper,
                           @Value("${worker.topics.acks}") String acksTopic,
                           @Value("${worker.topics.solutions}") String solutionsTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.acksTopic = acksTopic;
        this.solutionsTopic = solutionsTopic;
    }

    public void acknowledge(OptimizationAcknowledgedMessage ack) {
        send(acksTopic, ack.jobId(), ack);
    }

    public void publishSolution(OptimizationSolvedMessage solution) {
        send(solutionsTopic, solution.jobId(), solution);
    }

    private void send(String topic, UUID key, Object message) {
        try {
            kafkaTemplate.send(topic, key.toString(), objectMapper.writeValueAsString(message))
                    .get(10, TimeUnit.SECONDS);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize " + message, e);
        } catch (Exception e) {
            throw new IllegalStateException("Could not publish to " + topic, e);
        }
    }
}
