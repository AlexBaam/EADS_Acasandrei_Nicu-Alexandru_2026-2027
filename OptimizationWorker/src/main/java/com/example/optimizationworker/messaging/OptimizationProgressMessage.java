package com.example.optimizationworker.messaging;

import java.time.Instant;
import java.util.UUID;

/**
 * Topic vros.optimization.progress (Lab 7 Advanced): live progress of a job while it is solved.
 * VROS consumes it and pushes it to browsers over WebSocket/STOMP.
 *
 * stage: STARTED (a solver thread picked the job up) or SOLVING (percent = deliveries placed / total).
 * The final COMPLETED / FAILED state is NOT sent here: VROS announces it after saving the solution,
 * so a browser never sees "completed" before the result can actually be fetched.
 */
public record OptimizationProgressMessage(
        UUID jobId,
        String workerId,
        String stage,
        int percent,
        String message,
        Instant timestamp
) {}
