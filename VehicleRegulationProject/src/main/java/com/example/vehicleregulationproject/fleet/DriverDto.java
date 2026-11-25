package com.example.vehicleregulationproject.fleet;

import java.util.UUID;

public record DriverDto(
        UUID id,
        String name,
        String email,
        String phone,
        UUID vehicleId
) {}