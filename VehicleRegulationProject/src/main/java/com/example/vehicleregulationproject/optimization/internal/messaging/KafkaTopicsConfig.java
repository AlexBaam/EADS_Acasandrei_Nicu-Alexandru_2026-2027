package com.example.vehicleregulationproject.optimization.internal.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.converter.JsonMessageConverter;
import org.springframework.kafka.support.converter.RecordMessageConverter;

/**
 * Kafka setup on the VROS side.
 *
 * - The topic VROS PRODUCES to is declared here; KafkaAdmin creates it at startup if missing.
 *   3 partitions: up to 3 workers in one consumer group can share the load (Phase 5).
 * - On the wire every message is plain JSON TEXT (StringSerializer / StringDeserializer).
 *   The RecordMessageConverter turns that text into the Java type of the @KafkaListener
 *   method parameter. No Java class names travel in headers, so the worker is free to use
 *   its own classes – the JSON shape is the contract.
 */
@Configuration
public class KafkaTopicsConfig {

    @Bean
    NewTopic optimizationRequestsTopic(@Value("${vros.kafka.topics.requests}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }

    /** Lab 7 Advanced: the worker's progress events (also declared by the worker; whoever starts first creates it). */
    @Bean
    NewTopic optimizationProgressTopic(@Value("${vros.kafka.topics.progress}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }

    @Bean
    RecordMessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new JsonMessageConverter(objectMapper);
    }
}
