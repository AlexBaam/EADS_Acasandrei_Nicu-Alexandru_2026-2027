package com.example.vehicleregulationproject.domain.user.customer;
import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.domain.delivery.DeliveryEntity;
import com.example.vehicleregulationproject.domain.user.common.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryEntity> deliveries = new ArrayList<>();

    public CustomerEntity(UserEntity user, String address, Coordinates coordinates) {
        this.user = user;
        this.address = address;
        this.coordinates = coordinates;
    }
}