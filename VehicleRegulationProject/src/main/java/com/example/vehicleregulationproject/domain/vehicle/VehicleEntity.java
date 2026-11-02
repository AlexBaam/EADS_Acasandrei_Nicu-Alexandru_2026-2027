package com.example.vehicleregulationproject.domain.vehicle;

import com.example.vehicleregulationproject.domain.depot.DepotEntity;
import com.example.vehicleregulationproject.domain.driver.DriverEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class VehicleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getCapacity() { return capacity; }
    public void setCapacity(Double capacity) { this.capacity = capacity; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }

    public DepotEntity getDepot() { return depot; }
    public void setDepot(DepotEntity depot) { this.depot = depot; }

    public DriverEntity getDriver() { return driver; }
    public void setDriver(DriverEntity driver) { this.driver = driver; }

    @Override
    public String toString() {
        return "Vehicle{id=" + id + ", name='" + name + "', capacity=" + capacity + ", available=" + available + "}";
    }
}