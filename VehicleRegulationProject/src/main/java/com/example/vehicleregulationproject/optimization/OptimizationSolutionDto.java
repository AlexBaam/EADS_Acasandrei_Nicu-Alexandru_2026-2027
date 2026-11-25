package com.example.vehicleregulationproject.optimization;

import java.util.List;
import java.util.UUID;

/** The routes computed for a scenario. One route per used vehicle, stops in visiting order. */
public record OptimizationSolutionDto(
        UUID jobId,
        UUID scenarioId,
        String workerId,
        double totalDistanceKm,
        List<Route> routes,
        List<UUID> unassignedDeliveryIds,
        long computationMillis
) {
    /** depot -> deliveryIds[0] -> deliveryIds[1] -> ... -> depot */
    public record Route(UUID vehicleId, List<UUID> deliveryIds, double load, double distanceKm) {}
}
