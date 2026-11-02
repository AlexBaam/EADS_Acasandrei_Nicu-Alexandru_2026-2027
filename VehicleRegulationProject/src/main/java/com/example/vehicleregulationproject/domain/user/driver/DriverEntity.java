package com.example.vehicleregulationproject.domain.user.driver;

import com.example.vehicleregulationproject.domain.user.common.UserEntity;
import com.example.vehicleregulationproject.domain.vehicle.VehicleEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "drivers")
@Getter
@Setter
@NoArgsConstructor
public class DriverEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(cascade = CascadeType.ALL, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", unique = true, nullable = false)
    private UserEntity user;

    @OneToOne(mappedBy = "driver")
    private VehicleEntity vehicle;

    public DriverEntity(UserEntity user) {
        this.user = user;
    }
}