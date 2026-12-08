package com.example.optimizationworker.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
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
 *
 * Progress events (Lab 7 Advanced) are the exception: they are "fire and forget". A lost progress
 * update only makes a progress bar jump, so the solver thread does not wait for them.
 */
@Component
public class ResultPublisher {

    private static final Logger log = LoggerFactory.getLogger(ResultPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String acksTopic;
    private final String solutionsTopic;
    private final String progressTopic;
    private final String deadLetterTopic;

    public ResultPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper,
                           @Value("${worker.topics.acks}") String acksTopic,
                           @Value("${worker.topics.solutions}") String solutionsTopic,
                           @Value("${worker.topics.progress}") String progressTopic,
                           @Value("${worker.topics.requests}") String requestsTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.acksTopic = acksTopic;
        this.solutionsTopic = solutionsTopic;
        this.progressTopic = progressTopic;
        this.deadLetterTopic = requestsTopic + ".DLT";
    }

    public void acknowledge(OptimizationAcknowledgedMessage ack) {
        send(acksTopic, ack.jobId(), ack);
    }

    public void publishSolution(OptimizationSolvedMessage solution) {
        send(solutionsTopic, solution.jobId(), solution);
    }

    public void publishProgress(OptimizationProgressMessage progress) {
        try {
            kafkaTemplate.send(progressTopic, progress.jobId().toString(), objectMapper.writeValueAsString(progress))
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.debug("Progress update for job {} not delivered: {}", progress.jobId(), ex.getMessage());
                        }
                    });
        } catch (JsonProcessingException e) {
            log.warn("Cannot serialize progress of job {}", progress.jobId(), e);
        }
    }

    /**
     * Used when a job fails on a solver thread (after the listener already returned, so Kafka's
     * error handler can no longer see it). We do by hand what DeadLetterPublishingRecoverer does:
     * copy the request to the DLT with the exception in a header. DeadLetterListener then reports
     * the job as FAILED – exactly as for a request that failed inside the listener.
     */
    public void forwardToDeadLetter(OptimizationRequestedMessage request, Throwable error) {
        try {
            ProducerRecord<String, String> record = new ProducerRecord<>(deadLetterTopic,
                    request.jobId().toString(), objectMapper.writeValueAsString(request));
            record.headers().add(KafkaHeaders.DLT_EXCEPTION_MESSAGE,
                    String.valueOf(error.getMessage()).getBytes(StandardCharsets.UTF_8));
            record.headers().add(KafkaHeaders.DLT_ORIGINAL_TOPIC,
                    "background solver".getBytes(StandardCharsets.UTF_8));
            kafkaTemplate.send(record).get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Could not dead-letter job {}; it will stay ACKNOWLEDGED in VROS", request.jobId(), e);
        }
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
