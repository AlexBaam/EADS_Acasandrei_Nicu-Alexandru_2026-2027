package com.example.vehicleregulationproject.domain.driver;

import com.example.vehicleregulationproject.common.Person;
import com.example.vehicleregulationproject.common.Role;
import com.example.vehicleregulationproject.domain.vehicle.VehicleEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "drivers")
public class DriverEntity extends Person {

    @OneToOne(mappedBy = "driver")
    private VehicleEntity vehicle;

    public DriverEntity() {
        super();
    }

    public DriverEntity(String name, String email, String password, String phone) {
        super(name, email, password, Role.DRIVER, phone);
    }

    public VehicleEntity getVehicle() { return vehicle; }
    public void setVehicle(VehicleEntity vehicle) { this.vehicle = vehicle; }
}