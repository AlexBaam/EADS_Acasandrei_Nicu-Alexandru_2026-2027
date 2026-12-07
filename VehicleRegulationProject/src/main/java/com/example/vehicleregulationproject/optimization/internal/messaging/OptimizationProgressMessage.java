package com.example.vehicleregulationproject.optimization.internal.messaging;

import java.time.Instant;
import java.util.UUID;

/**
 * Topic vros.optimization.progress (Worker -> VROS, Lab 7 Advanced): live progress while a job is solved.
 * stage = STARTED or SOLVING; percent = deliveries placed / total. Final states arrive on the solutions topic.
 */
public record OptimizationProgressMessage(
        UUID jobId,
        String workerId,
        String stage,
        int percent,
        String message,
        Instant timestamp
) {}
