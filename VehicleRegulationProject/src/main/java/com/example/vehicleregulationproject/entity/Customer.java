package com.example.vehicleregulationproject.entity;

import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.common.Person;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer extends Person {

    @Column(nullable = false)
    private String address;

    @Embedded
    private Coordinates coordinates;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Delivery> deliveries = new ArrayList<>();

    public Customer() {
        super();
    }

    public Customer(String name, String email, String phone, String address, Coordinates coordinates) {
        super(name, email, phone);
        this.address = address;
        this.coordinates = coordinates;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }

    public List<Delivery> getDeliveries() { return deliveries; }
    public void setDeliveries(List<Delivery> deliveries) { this.deliveries = deliveries; }

    public void addDelivery(Delivery delivery) {
        deliveries.add(delivery);
        delivery.setCustomer(this);
    }

    public void removeDelivery(Delivery delivery) {
        deliveries.remove(delivery);
        delivery.setCustomer(null);
    }

    @Override
    public String toString() {
        return "Customer{id=" + getId() + ", name='" + getName() + "', address='" + address + "', coordinates=" + coordinates + "}";
    }
}