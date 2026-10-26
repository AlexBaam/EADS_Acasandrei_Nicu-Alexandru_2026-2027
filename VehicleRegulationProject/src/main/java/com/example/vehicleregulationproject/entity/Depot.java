package com.example.vehicleregulationproject.entity;

import com.example.vehicleregulationproject.common.Coordinates;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "depots")
public class Depot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Embedded
    private Coordinates coordinates;

    @OneToMany(mappedBy = "depot", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Vehicle> vehicles = new ArrayList<>();

    public Depot() {}

    public Depot(String name, Coordinates coordinates) {
        this.name = name;
        this.coordinates = coordinates;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }

    public List<Vehicle> getVehicles() { return vehicles; }
    public void setVehicles(List<Vehicle> vehicles) { this.vehicles = vehicles; }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
        vehicle.setDepot(this);
    }

    @Override
    public String toString() {
        return "Depot{id=" + id + ", name='" + name + "', coordinates=" + coordinates + "}";
    }
}