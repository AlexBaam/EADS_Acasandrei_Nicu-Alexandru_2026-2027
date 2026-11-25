package com.example.vehicleregulationproject.delivery.internal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root of the delivery module.
 *
 * DDD rule "reference other aggregates by identity": the customer is stored as a plain
 * UUID, not as a @ManyToOne CustomerEntity. CustomerEntity is an internal class of the
 * customer module, so pointing at it would couple the two modules (and created a cycle,
 * because CustomerEntity also held a list of deliveries).
 */
@Entity
@Table(name = "deliveries")
@Getter
@Setter
public class DeliveryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private Double quantity;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private Instant timestamp;

    public DeliveryEntity() {
        this.timestamp = Instant.now();
    }

    public DeliveryEntity(UUID customerId, Double quantity, String notes) {
        this.customerId = customerId;
        this.quantity = quantity;
        this.notes = notes;
        this.timestamp = Instant.now();
    }
}
