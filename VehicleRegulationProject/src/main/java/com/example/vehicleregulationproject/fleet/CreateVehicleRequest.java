package com.example.vehicleregulationproject.fleet;

import java.util.UUID;

public record CreateVehicleRequest(
        String name,
        Double capacity,
        UUID depotId
) {}