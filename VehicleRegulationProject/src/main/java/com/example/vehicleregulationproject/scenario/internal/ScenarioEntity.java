package com.example.vehicleregulationproject.scenario.internal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Aggregate root of the scenario module: a named set of vehicles and deliveries
 * to be optimized together.
 *
 * Before: @ManyToMany Set<VehicleEntity> and Set<DeliveryEntity>, i.e. direct references to
 * INTERNAL entities of the fleet and delivery modules.
 * Now: @ElementCollection of ids. The database is the same many-to-many join tables
 * (scenario_vehicles, scenario_deliveries); only the Java model stops crossing module borders.
 * To get the vehicle/delivery details, the scenario module will ask the fleet and delivery
 * public APIs (Phase 4).
 */
@Entity
@Table(name = "scenarios")
@Getter
@Setter
@NoArgsConstructor
public class ScenarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @ElementCollection
    @CollectionTable(name = "scenario_vehicles", joinColumns = @JoinColumn(name = "scenario_id"))
    @Column(name = "vehicle_id", nullable = false)
    private Set<UUID> vehicleIds = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "scenario_deliveries", joinColumns = @JoinColumn(name = "scenario_id"))
    @Column(name = "delivery_id", nullable = false)
    private Set<UUID> deliveryIds = new HashSet<>();

    public ScenarioEntity(String name) {
        this.name = name;
    }

    public void addVehicle(UUID vehicleId) {
        this.vehicleIds.add(vehicleId);
    }

    public void addDelivery(UUID deliveryId) {
        this.deliveryIds.add(deliveryId);
    }
}
