package com.example.optimizationworker.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.converter.JsonMessageConverter;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Kafka setup of the worker.
 *
 * Topics: the worker declares the topics it PRODUCES to (acks, solutions) and its dead-letter topic.
 *
 * Error handling = RETRY, then DEAD-LETTER:
 *   1. the listener throws  -> DefaultErrorHandler waits backoff-ms and gives the SAME record again
 *   2. after max-attempts   -> DeadLetterPublishingRecoverer copies the record to "<topic>.DLT"
 *                              (with headers describing the exception), the offset is committed,
 *                              and the worker moves on to the next message
 *   Without this, one "poison" message would be retried forever and block its whole partition.
 *   InvalidProblemException is NOT retried: a wrong request stays wrong, retrying only wastes time.
 */
@Configuration
public class WorkerKafkaConfig {

    private static final Logger log = LoggerFactory.getLogger(WorkerKafkaConfig.class);

    @Bean
    NewTopic acksTopic(@Value("${worker.topics.acks}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic solutionsTopic(@Value("${worker.topics.solutions}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }

    /** Lab 7 Advanced: live progress, consumed by VROS and pushed to browsers over WebSocket/STOMP. */
    @Bean
    NewTopic progressTopic(@Value("${worker.topics.progress}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }

    /** Same partition count as the requests topic: a failed record goes to the same partition number. */
    @Bean
    NewTopic requestsDeadLetterTopic(@Value("${worker.topics.requests}") String requests) {
        return TopicBuilder.name(requests + ".DLT").partitions(3).replicas(1).build();
    }

    /** JSON text on the wire -> the Java type of the @KafkaListener parameter. */
    @Bean
    RecordMessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new JsonMessageConverter(objectMapper);
    }

    /** Picked up by Spring Boot and used by every @KafkaListener in this application. */
    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> template,
                                          @Value("${worker.retry.max-attempts}") long maxAttempts,
                                          @Value("${worker.retry.backoff-ms}") long backoffMs) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template,
                (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition()));

        // FixedBackOff(interval, maxRetries): retries = attempts - 1 (the first try is not a retry)
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(backoffMs, maxAttempts - 1));
        handler.addNotRetryableExceptions(InvalidProblemException.class);
        handler.setRetryListeners((record, ex, attempt) ->
                log.warn("Attempt {} failed for record {}-{}@{}: {}", attempt, record.topic(),
                        record.partition(), record.offset(),
                        // the listener's exception arrives wrapped; show the real cause
                        ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage()));
        return handler;
    }
}
