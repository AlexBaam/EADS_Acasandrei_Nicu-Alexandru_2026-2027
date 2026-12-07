package com.example.vehicleregulationproject.optimization.internal.messaging;

import com.example.vehicleregulationproject.optimization.internal.OptimizationJobUpdater;
import com.example.vehicleregulationproject.optimization.internal.live.JobUpdatesBroadcaster;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes what the worker sends back. The JSON text of each record is converted to the
 * method parameter type by the RecordMessageConverter (see KafkaTopicsConfig).
 * groupId "vros-api": if VROS runs on several instances, each message is handled by ONE of them.
 *
 * After the database update has COMMITTED (the updater is @Transactional), the change is pushed
 * to WebSocket clients (Lab 7 Advanced).
 */
@Component
public class OptimizationResultListener {

    private final OptimizationJobUpdater jobUpdater;
    private final JobUpdatesBroadcaster broadcaster;

    public OptimizationResultListener(OptimizationJobUpdater jobUpdater, JobUpdatesBroadcaster broadcaster) {
        this.jobUpdater = jobUpdater;
        this.broadcaster = broadcaster;
    }

    @KafkaListener(topics = "${vros.kafka.topics.acks}", groupId = "vros-api")
    public void onAcknowledged(OptimizationAcknowledgedMessage ack) {
        jobUpdater.markAcknowledged(ack);
        broadcaster.acknowledged(ack);
    }

    @KafkaListener(topics = "${vros.kafka.topics.solutions}", groupId = "vros-api")
    public void onSolved(OptimizationSolvedMessage solution) {
        jobUpdater.complete(solution);
        broadcaster.finished(solution);
    }
}
