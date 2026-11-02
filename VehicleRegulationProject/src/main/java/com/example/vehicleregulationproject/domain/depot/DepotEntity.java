package com.example.vehicleregulationproject.domain.depot;

import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.domain.vehicle.VehicleEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "depots")
public class DepotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Embedded
    private Coordinates coordinates;

    @OneToMany(mappedBy = "depot", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<VehicleEntity> vehicles = new ArrayList<>();

    public DepotEntity() {}

    public DepotEntity(String name, Coordinates coordinates) {
        this.name = name;
        this.coordinates = coordinates;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }

    public List<VehicleEntity> getVehicles() { return vehicles; }
    public void setVehicles(List<VehicleEntity> vehicles) { this.vehicles = vehicles; }

    public void addVehicle(VehicleEntity vehicle) {
        vehicles.add(vehicle);
        vehicle.setDepot(this);
    }

    @Override
    public String toString() {
        return "Depot{id=" + id + ", name='" + name + "', coordinates=" + coordinates + "}";
    }
}