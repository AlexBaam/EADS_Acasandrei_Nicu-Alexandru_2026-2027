package com.example.vehicleregulationproject.domain.customer;

import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.common.Person;
import com.example.vehicleregulationproject.common.Role;
import com.example.vehicleregulationproject.domain.delivery.DeliveryEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class CustomerEntity extends Person {

    @Column(nullable = false)
    private String address;

    @Embedded
    private Coordinates coordinates;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryEntity> deliveries = new ArrayList<>();

    public CustomerEntity() {
        super();
    }

    // Updated constructor matching the new Person base class
    public CustomerEntity(String name, String email, String password, String phone, String address, Coordinates coordinates) {
        super(name, email, password, Role.CUSTOMER, phone);
        this.address = address;
        this.coordinates = coordinates;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }

    public List<DeliveryEntity> getDeliveries() { return deliveries; }
    public void setDeliveries(List<DeliveryEntity> deliveries) { this.deliveries = deliveries; }

    public void addDelivery(DeliveryEntity delivery) {
        deliveries.add(delivery);
        delivery.setCustomer(this);
    }

    public void removeDelivery(DeliveryEntity delivery) {
        deliveries.remove(delivery);
        delivery.setCustomer(null);
    }
}