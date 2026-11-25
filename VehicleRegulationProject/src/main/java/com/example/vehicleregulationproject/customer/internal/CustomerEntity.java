package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.identity.UserEntity;
import com.example.vehicleregulationproject.shared.Coordinates;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Aggregate root of the customer module.
 * The old "List<DeliveryEntity> deliveries" field was removed: deliveries belong to the
 * delivery module, which keeps the customer's id instead.
 * The link to UserEntity stays an object reference on purpose: Lab 6 says customers ARE users,
 * and UserEntity is published in the identity module's public API.
 */
@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(cascade = CascadeType.ALL, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", unique = true, nullable = false)
    private UserEntity user;

    @Column(nullable = false)
    private String address;

    @Embedded
    private Coordinates coordinates;

    public CustomerEntity(UserEntity user, String address, Coordinates coordinates) {
        this.user = user;
        this.address = address;
        this.coordinates = coordinates;
    }
}
