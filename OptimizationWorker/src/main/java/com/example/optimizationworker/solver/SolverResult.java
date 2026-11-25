package com.example.optimizationworker.solver;

import java.util.List;
import java.util.UUID;

/** Output of the solver: one route per used vehicle + deliveries no vehicle could take. */
public record SolverResult(List<VehicleRoute> routes, List<UUID> unassignedDeliveryIds, double totalDistanceKm) {

    /** depot -> deliveryIds (in this order) -> depot */
    public record VehicleRoute(UUID vehicleId, List<UUID> deliveryIds, double load, double distanceKm) {}
}
