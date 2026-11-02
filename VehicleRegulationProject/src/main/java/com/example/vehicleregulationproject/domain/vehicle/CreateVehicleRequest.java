package com.example.vehicleregulationproject.domain.vehicle;

import java.util.UUID;

public record CreateVehicleRequest(
        String name,
        Double capacity,
        UUID depotId
) {}