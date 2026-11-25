package com.example.vehicleregulationproject.fleet.internal;

import com.example.vehicleregulationproject.shared.Coordinates;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "depots")
@Getter
@Setter
@NoArgsConstructor
public class DepotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Embedded
    private Coordinates coordinates;

    @OneToMany(mappedBy = "depot", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<VehicleEntity> vehicles = new ArrayList<>();

    public DepotEntity(String name, Coordinates coordinates) {
        this.name = name;
        this.coordinates = coordinates;
    }

    public void addVehicle(VehicleEntity vehicle) {
        vehicles.add(vehicle);
        vehicle.setDepot(this);
    }
}