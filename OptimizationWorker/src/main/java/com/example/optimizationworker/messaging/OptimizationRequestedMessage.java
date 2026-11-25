package com.example.optimizationworker.messaging;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * The worker's OWN copy of the request contract (topic vros.optimization.requests).
 * Same JSON shape as VROS's class, different Java class: the two projects share no code.
 */
public record OptimizationRequestedMessage(
        UUID jobId,
        UUID scenarioId,
        String scenarioName,
        Instant requestedAt,
        Location depot,
        List<VehicleSpec> vehicles,
        List<DeliverySpec> deliveries,
        boolean simulateFailure
) {
    public record Location(double latitude, double longitude) {}
    public record VehicleSpec(UUID id, String name, double capacity) {}
    public record DeliverySpec(UUID id, UUID customerId, double latitude, double longitude, double quantity) {}
}
