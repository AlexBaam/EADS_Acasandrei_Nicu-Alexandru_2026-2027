package com.example.vehicleregulationproject.domain.user.customer;

import com.example.vehicleregulationproject.common.Coordinates;

import java.util.UUID;

public record CustomerDto(
        UUID id,
        String name,
        String email,
        String phone,
        String address,
        Coordinates coordinates
) {}