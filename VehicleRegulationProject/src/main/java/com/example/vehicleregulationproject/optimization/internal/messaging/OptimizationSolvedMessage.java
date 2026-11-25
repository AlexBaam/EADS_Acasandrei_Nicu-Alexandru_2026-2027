package com.example.vehicleregulationproject.optimization.internal.messaging;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Topic vros.optimization.solutions   (Worker -> VROS)
 * status = COMPLETED (routes filled) or FAILED (failureReason filled, sent by the worker's DLT handler).
 */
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
}
