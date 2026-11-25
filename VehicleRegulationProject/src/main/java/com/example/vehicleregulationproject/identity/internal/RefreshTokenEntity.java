package com.example.vehicleregulationproject.identity.internal;

import com.example.vehicleregulationproject.identity.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * One active refresh token per user (user_id is UNIQUE).
 * Only the SHA-256 HASH of the token is stored, like a password: if the database leaks,
 * the attacker gets hashes that cannot be sent to /api/auth/refresh.
 */
@Entity
@Table(name = "refresh_tokens")
@Getter @Setter
@NoArgsConstructor
public class RefreshTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private UserEntity user;

    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    @Column(nullable = false)
    private Instant expiryDate;
}
