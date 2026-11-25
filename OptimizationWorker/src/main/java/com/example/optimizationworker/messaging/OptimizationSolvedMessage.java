package com.example.optimizationworker.messaging;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Topic vros.optimization.solutions: the routes (status COMPLETED) or the reason it failed (status FAILED). */
public record OptimizationSolvedMessage(
        UUID jobId,
        UUID scenarioId,
        String status,
        String workerId,
        double totalDistanceKm,
        List<Route> routes,
        List<UUID> unassignedDeliveryIds,
        long computationMillis,
        String failureReason,
        Instant finishedAt
) {
    public record Route(UUID vehicleId, List<UUID> deliveryIds, double load, double distanceKm) {}

    public static OptimizationSolvedMessage failed(UUID jobId, UUID scenarioId, String workerId, String reason) {
        return new OptimizationSolvedMessage(jobId, scenarioId, "FAILED", workerId, 0, List.of(), List.of(), 0,
                reason, Instant.now());
    }
}
