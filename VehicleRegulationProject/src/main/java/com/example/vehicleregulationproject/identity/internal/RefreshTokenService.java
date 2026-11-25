package com.example.vehicleregulationproject.identity.internal;

import com.example.vehicleregulationproject.identity.UserEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Refresh tokens: long-lived (7 days), OPAQUE (a random string, not a JWT), stored server-side.
 *
 * Why two tokens?
 *   access token  – short (15 min), self-contained JWT, checked on EVERY request without the DB,
 *                   but cannot be revoked -> keep it short so a stolen one is useless quickly.
 *   refresh token – long, checked only at /api/auth/refresh, lives in the DB -> can be revoked
 *                   (logout deletes it) and rotated.
 *
 * ROTATION: every successful refresh issues a NEW refresh token and invalidates the old one.
 * A refresh token therefore works exactly once. If an attacker steals one and uses it, the real
 * user's next refresh fails (their token was already replaced) and they must log in again,
 * which kills the attacker's session too. Without rotation a stolen token works for 7 days.
 */
@Service
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final Duration refreshTokenTtl;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               UserRepository userRepository,
                               JwtService jwtService,
                               @Value("${vros.security.jwt.refresh-token-ttl}") String refreshTokenTtl) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.refreshTokenTtl = Duration.parse(refreshTokenTtl); // e.g. P7D = 7 days
    }

    /** Called at login. Returns the RAW token (sent to the client once); only its hash is stored. */
    @Transactional
    public String issueFor(String email) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidRefreshTokenException("User not found"));

        RefreshTokenEntity entity = refreshTokenRepository.findByUser(user).orElseGet(() -> {
            RefreshTokenEntity e = new RefreshTokenEntity();
            e.setUser(user);
            return e;
        });
        return storeNewToken(entity);
    }

    /** Called at /api/auth/refresh: validates the old token, ROTATES it, returns new access + refresh tokens. */
    @Transactional
    public AuthResponse rotate(String presentedToken) {
        if (presentedToken == null || presentedToken.isBlank()) {
            throw new InvalidRefreshTokenException("Refresh token is missing");
        }
        RefreshTokenEntity entity = refreshTokenRepository.findByTokenHash(hash(presentedToken))
                .orElseThrow(() -> new InvalidRefreshTokenException(
                        "Refresh token is invalid or was already used. Please log in again."));

        if (entity.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(entity);
            throw new InvalidRefreshTokenException("Refresh token expired. Please log in again.");
        }

        String newRefreshToken = storeNewToken(entity); // the presented token stops working here
        String newAccessToken = jwtService.generateAccessToken(new SecurityUser(entity.getUser()));
        return new AuthResponse(newAccessToken, newRefreshToken, jwtService.accessTokenTtlSeconds());
    }

    private String storeNewToken(RefreshTokenEntity entity) {
        byte[] bytes = new byte[32]; // 256 random bits: impossible to guess
        RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        entity.setTokenHash(hash(rawToken));
        entity.setExpiryDate(Instant.now().plus(refreshTokenTtl));
        refreshTokenRepository.save(entity);
        return rawToken;
    }

    /**
     * SHA-256 is enough here (no salt / BCrypt needed): unlike passwords, the token is 256 random
     * bits, so there is nothing to brute-force or look up in a dictionary.
     */
    static String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
