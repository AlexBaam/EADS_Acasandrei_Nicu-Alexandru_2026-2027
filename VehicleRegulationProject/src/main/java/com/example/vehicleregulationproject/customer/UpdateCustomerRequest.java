package com.example.vehicleregulationproject.customer;

import com.example.vehicleregulationproject.shared.Coordinates;

public record UpdateCustomerRequest(
        String name,
        String phone,
        String address,
        Coordinates coordinates
) {}