package com.example.vehicleregulationproject.domain.vehicle;

import com.example.vehicleregulationproject.domain.depot.DepotEntity;
import com.example.vehicleregulationproject.domain.user.driver.DriverEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "vehicles")
public class VehicleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Double capacity;

    @Column(nullable = false)
    private Boolean available = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "depot_id", nullable = false)
    private DepotEntity depot;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", unique = true)
    private DriverEntity driver;

    public VehicleEntity() {}

    public VehicleEntity(String name, Double capacity, DepotEntity depot) {
        this.name = name;
        this.capacity = capacity;
        this.depot = depot;
        this.available = true;
    }
}