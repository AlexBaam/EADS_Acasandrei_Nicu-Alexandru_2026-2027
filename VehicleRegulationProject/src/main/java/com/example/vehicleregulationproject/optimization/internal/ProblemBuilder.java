package com.example.vehicleregulationproject.optimization.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV1;
import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.delivery.DeliveryDto;
import com.example.vehicleregulationproject.delivery.DeliveryService;
import com.example.vehicleregulationproject.fleet.DepotDto;
import com.example.vehicleregulationproject.fleet.DepotService;
import com.example.vehicleregulationproject.fleet.VehicleDto;
import com.example.vehicleregulationproject.fleet.VehicleService;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationRequestedMessage;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationRequestedMessage.DeliverySpec;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationRequestedMessage.Location;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationRequestedMessage.VehicleSpec;
import com.example.vehicleregulationproject.scenario.ScenarioDto;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Collects everything the solver needs from four modules (through their public APIs) and
 * freezes it into one message. Later changes to vehicles/customers do not affect a job
 * that was already submitted.
 */
@Component
public class ProblemBuilder {

    private final VehicleService vehicleService;
    private final DepotService depotService;
    private final DeliveryService deliveryService;
    private final CustomerService customerService;

    public ProblemBuilder(VehicleService vehicleService, DepotService depotService,
                          DeliveryService deliveryService, CustomerService customerService) {
        this.vehicleService = vehicleService;
        this.depotService = depotService;
        this.deliveryService = deliveryService;
        this.customerService = customerService;
    }

    public OptimizationRequestedMessage build(UUID jobId, ScenarioDto scenario, boolean simulateFailure) {
        List<VehicleDto> vehicles = scenario.vehicleIds().stream()
                .map(vehicleService::getVehicleById)
                .filter(v -> Boolean.TRUE.equals(v.available()))
                .toList();
        if (vehicles.isEmpty()) {
            throw new IllegalArgumentException("Scenario " + scenario.id() + " has no available vehicle");
        }

        // Every vehicle starts and ends at its depot. This version solves single-depot problems.
        Set<UUID> depotIds = vehicles.stream().map(VehicleDto::depotId).collect(Collectors.toSet());
        if (depotIds.size() != 1) {
            throw new IllegalArgumentException("All vehicles of a scenario must belong to the same depot, found " + depotIds.size());
        }
        DepotDto depot = depotService.getDepotById(depotIds.iterator().next());

        List<DeliverySpec> deliveries = scenario.deliveryIds().stream()
                .map(deliveryService::getDeliveryById)
                .map(this::toSpec)
                .toList();

        return new OptimizationRequestedMessage(
                jobId,
                scenario.id(),
                scenario.name(),
                Instant.now(),
                new Location(depot.coordinates().getLatitude(), depot.coordinates().getLongitude()),
                vehicles.stream().map(v -> new VehicleSpec(v.id(), v.name(), v.capacity())).toList(),
                deliveries,
                simulateFailure
        );
    }

    private DeliverySpec toSpec(DeliveryDto delivery) {
        CustomerDtoV1 customer = customerService.getCustomerById(delivery.customerId());
        return new DeliverySpec(
                delivery.id(),
                delivery.customerId(),
                customer.getCoordinates().getLatitude(),
                customer.getCoordinates().getLongitude(),
                delivery.quantity());
    }
}
