package com.example.vehicleregulationproject.optimization.internal.messaging;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Topic vros.optimization.requests   (VROS -> Worker)
 *
 * A SELF-CONTAINED snapshot of the problem: the worker gets everything it needs (coordinates,
 * capacities, quantities) in the message, so it never calls VROS or reads VROS's database.
 * The two applications share only this JSON contract – each keeps its own Java copy of it.
 */
public record OptimizationRequestedMessage(
        UUID jobId,
        UUID scenarioId,
        String scenarioName,
        Instant requestedAt,
        Location depot,
        List<VehicleSpec> vehicles,
        List<DeliverySpec> deliveries,
        boolean simulateFailure          // test hook: makes the worker fail, to demonstrate retry + DLT
) {
    public record Location(double latitude, double longitude) {}
    public record VehicleSpec(UUID id, String name, double capacity) {}
    public record DeliverySpec(UUID id, UUID customerId, double latitude, double longitude, double quantity) {}
}
