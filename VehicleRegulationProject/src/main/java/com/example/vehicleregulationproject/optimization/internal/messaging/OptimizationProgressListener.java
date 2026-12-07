package com.example.vehicleregulationproject.optimization.internal.messaging;

import com.example.vehicleregulationproject.optimization.internal.live.JobUpdatesBroadcaster;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Lab 7 Advanced: consumes the worker's progress events and forwards them to browsers (STOMP).
 *
 * Kafka consumer GROUPS decide "queue" vs "broadcast":
 *   - acks/solutions use the fixed group "vros-api": with several VROS instances only ONE of them
 *     updates the database for each message (work is shared, like a queue).
 *   - progress uses a NEW random group per VROS instance: EVERY instance gets EVERY progress event
 *     (publish/subscribe), so each can push it to the browsers connected to it.
 * auto.offset.reset=latest: a fresh group starts at the end of the topic instead of replaying old
 * progress. Progress is not stored in the database: it is only useful while it is happening.
 */
@Component
public class OptimizationProgressListener {

    private final JobUpdatesBroadcaster broadcaster;

    public OptimizationProgressListener(JobUpdatesBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @KafkaListener(topics = "${vros.kafka.topics.progress}",
                   groupId = "vros-live-#{T(java.util.UUID).randomUUID()}",
                   properties = "auto.offset.reset=latest")
    public void onProgress(OptimizationProgressMessage progress) {
        broadcaster.progress(progress);
    }
}
