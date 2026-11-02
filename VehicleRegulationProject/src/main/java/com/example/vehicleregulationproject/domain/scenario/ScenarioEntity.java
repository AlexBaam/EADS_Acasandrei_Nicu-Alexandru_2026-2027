package com.example.vehicleregulationproject.domain.scenario;

import com.example.vehicleregulationproject.domain.delivery.DeliveryEntity;
import com.example.vehicleregulationproject.domain.vehicle.VehicleEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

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

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "scenario_vehicles",
            joinColumns = @JoinColumn(name = "scenario_id"),
            inverseJoinColumns = @JoinColumn(name = "vehicle_id")
    )
    private Set<VehicleEntity> vehicles = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "scenario_deliveries",
            joinColumns = @JoinColumn(name = "scenario_id"),
            inverseJoinColumns = @JoinColumn(name = "delivery_id")
    )
    private Set<DeliveryEntity> deliveries = new HashSet<>();

    public ScenarioEntity(String name) {
        this.name = name;
    }

    public void addVehicle(VehicleEntity vehicle) {
        this.vehicles.add(vehicle);
    }

    public void addDelivery(DeliveryEntity delivery) {
        this.deliveries.add(delivery);
    }
}