package com.example.vehicleregulationproject.optimization.internal.live;

import java.util.UUID;

/**
 * What a browser receives over STOMP for every change of an optimization job.
 *
 * status: PENDING | ACKNOWLEDGED | RUNNING | COMPLETED | FAILED
 *         (RUNNING comes from the worker's progress events; the others from VROS itself)
 * percent: 0-100 while RUNNING, 100 when COMPLETED, otherwise 0
 * timestamp: ISO-8601 text, so no date-format setup is needed on the STOMP converter
 */
public record JobUpdate(
        UUID jobId,
        String status,
        int percent,
        String message,
        String workerId,
        String timestamp
) {}
