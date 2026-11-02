package com.example.vehicleregulationproject.domain.customer;

import com.example.vehicleregulationproject.common.Coordinates;

public record CustomerDto(
        Long id,
        String name,
        String email,
        String phone,
        String address,
        Coordinates coordinates
) {}