package com.example.vehicleregulationproject.optimization;

import java.time.Instant;
import java.util.UUID;

public record OptimizationJobDto(
        UUID id,
        UUID scenarioId,
        JobStatus status,
        Instant createdAt,
        Instant acknowledgedAt,
        Instant completedAt,
        String workerId,
        String failureReason
) {}
