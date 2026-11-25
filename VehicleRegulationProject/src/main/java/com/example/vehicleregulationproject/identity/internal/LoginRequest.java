package com.example.vehicleregulationproject.identity.internal;

public record LoginRequest(
        String email,
        String password
) {}