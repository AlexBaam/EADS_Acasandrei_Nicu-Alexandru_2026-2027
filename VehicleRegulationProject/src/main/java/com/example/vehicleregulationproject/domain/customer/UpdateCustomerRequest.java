package com.example.vehicleregulationproject.domain.customer;

import com.example.vehicleregulationproject.common.Coordinates;

public record UpdateCustomerRequest(
        String name,
        String phone,
        String address,
        Coordinates coordinates
) {}