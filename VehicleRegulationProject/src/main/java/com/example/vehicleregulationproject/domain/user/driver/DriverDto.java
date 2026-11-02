package com.example.vehicleregulationproject.domain.user.driver;

import java.util.UUID;

public record DriverDto(
        UUID id,
        String name,
        String email,
        String phone,
        UUID vehicleId
) {}