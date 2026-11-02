package com.example.vehicleregulationproject.domain.auth;

public record RegisterCustomerRequest(
        String name,
        String email,
        String password,
        String phone,
        String address
) {}