package com.example.vehicleregulationproject.domain.delivery;

import com.example.vehicleregulationproject.domain.user.customer.CustomerEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deliveries")
@Getter
@Setter
public class DeliveryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @Column(nullable = false)
    private Double quantity;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private Instant timestamp;

    public DeliveryEntity() {
        this.timestamp = Instant.now();
    }

    public DeliveryEntity(CustomerEntity customer, Double quantity, String notes) {
        this.customer = customer;
        this.quantity = quantity;
        this.notes = notes;
        this.timestamp = Instant.now();
    }
}