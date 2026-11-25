package com.example.vehicleregulationproject.identity.internal;

import com.example.vehicleregulationproject.identity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, UUID> {
    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);
    Optional<RefreshTokenEntity> findByUser(UserEntity user);

    @Modifying
    int deleteByUser(UserEntity user);
}
