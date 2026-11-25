package com.example.vehicleregulationproject.identity.internal;

/**
 * Same field names as an OAuth2 token response would use in camelCase:
 * the client stores both tokens and refreshes shortly before expiresIn seconds have passed.
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String type,
        long expiresIn
) {
    public AuthResponse(String accessToken, String refreshToken, long expiresIn) {
        this(accessToken, refreshToken, "Bearer", expiresIn);
    }
}
