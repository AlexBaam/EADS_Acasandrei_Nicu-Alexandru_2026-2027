package com.example.vehicleregulationproject.domain.driver;

public record DriverDto(
        Long id,
        String name,
        String email,
        String phone,
        Long vehicleId
) {}