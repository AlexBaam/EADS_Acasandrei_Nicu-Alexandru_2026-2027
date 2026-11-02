package com.example.vehicleregulationproject.domain.vehicle;

import java.util.UUID;

public record VehicleDto(
        UUID id,
        String name,
        Double capacity,
        Boolean available,
        UUID depotId,
        UUID driverId
) {}