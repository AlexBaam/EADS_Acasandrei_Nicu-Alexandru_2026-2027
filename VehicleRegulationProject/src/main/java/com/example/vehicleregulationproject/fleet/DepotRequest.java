package com.example.vehicleregulationproject.fleet;

import com.example.vehicleregulationproject.shared.Coordinates;

public record DepotRequest(
        String name,
        Coordinates coordinates
) {}