package com.example.vehicleregulationproject.domain.auth;

public record LoginRequest(
        String email,
        String password
) {}