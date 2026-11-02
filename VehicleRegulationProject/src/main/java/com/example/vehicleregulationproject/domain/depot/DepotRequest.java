package com.example.vehicleregulationproject.domain.depot;

import com.example.vehicleregulationproject.common.Coordinates;

public record DepotRequest(
        String name,
        Coordinates coordinates
) {}