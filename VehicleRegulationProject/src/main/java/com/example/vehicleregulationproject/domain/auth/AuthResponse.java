package com.example.vehicleregulationproject.domain.auth;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String type
) {
    public AuthResponse(String accessToken, String refreshToken) {
        this(accessToken, refreshToken, "Bearer");
    }
}