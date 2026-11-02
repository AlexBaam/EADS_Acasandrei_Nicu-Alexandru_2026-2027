package com.example.vehicleregulationproject.domain.user.customer;

import com.example.vehicleregulationproject.common.Coordinates;

public record UpdateCustomerRequest(
        String name,
        String phone,
        String address,
        Coordinates coordinates
) {}