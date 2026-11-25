package com.example.vehicleregulationproject.customer;

public record RegisterCustomerRequest(
        String name,
        String email,
        String password,
        String phone,
        String address
) {}