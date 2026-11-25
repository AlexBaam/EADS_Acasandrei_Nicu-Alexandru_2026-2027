package com.example.vehicleregulationproject.optimization.internal.messaging;

import com.example.vehicleregulationproject.optimization.internal.OptimizationJobUpdater;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes what the worker sends back. The JSON text of each record is converted to the
 * method parameter type by the RecordMessageConverter (see KafkaTopicsConfig).
 * groupId "vros-api": if VROS runs on several instances, each message is handled by ONE of them.
 */
@Component
public class OptimizationResultListener {

    private final OptimizationJobUpdater jobUpdater;

    public OptimizationResultListener(OptimizationJobUpdater jobUpdater) {
        this.jobUpdater = jobUpdater;
    }

    @KafkaListener(topics = "${vros.kafka.topics.acks}", groupId = "vros-api")
    public void onAcknowledged(OptimizationAcknowledgedMessage ack) {
        jobUpdater.markAcknowledged(ack);
    }

    @KafkaListener(topics = "${vros.kafka.topics.solutions}", groupId = "vros-api")
    public void onSolved(OptimizationSolvedMessage solution) {
        jobUpdater.complete(solution);
    }
}
