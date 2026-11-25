package com.example.optimizationworker.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * DLQ HANDLER: reads the dead-letter topic.
 * A record lands here only after all retries failed (or immediately for invalid requests).
 * We log it with the original error and tell VROS the job FAILED, so the job does not stay
 * ACKNOWLEDGED forever. The record stays in the DLT for later inspection or manual replay.
 */
@Component
public class DeadLetterListener {

    private static final Logger log = LoggerFactory.getLogger(DeadLetterListener.class);

    private final ResultPublisher publisher;
    private final WorkerIdentity worker;
    private final ObjectMapper objectMapper;

    public DeadLetterListener(ResultPublisher publisher, WorkerIdentity worker, ObjectMapper objectMapper) {
        this.publisher = publisher;
        this.worker = worker;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${worker.topics.requests}.DLT", groupId = "optimization-workers-dlt")
    public void onDeadLetter(ConsumerRecord<String, String> record) {
        String error = header(record, KafkaHeaders.DLT_EXCEPTION_MESSAGE);
        String originalTopic = header(record, KafkaHeaders.DLT_ORIGINAL_TOPIC);
        log.error("DEAD LETTER from {} (key {}): {}", originalTopic, record.key(), error);

        OptimizationRequestedMessage request;
        try {
            request = objectMapper.readValue(record.value(), OptimizationRequestedMessage.class);
        } catch (Exception unreadable) {
            // Not even valid JSON: there is no job id to report. Keep it in the DLT, only log.
            log.error("Dead letter is not a readable optimization request; no job can be marked FAILED", unreadable);
            return;
        }
        publisher.publishSolution(OptimizationSolvedMessage.failed(
                request.jobId(), request.scenarioId(), worker.id(), "Gave up: " + error));
    }

    private static String header(ConsumerRecord<?, ?> record, String name) {
        Header header = record.headers().lastHeader(name);
        return header == null ? "?" : new String(header.value(), StandardCharsets.UTF_8);
    }
}
