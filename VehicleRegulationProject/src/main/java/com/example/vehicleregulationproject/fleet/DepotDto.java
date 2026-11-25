package com.example.vehicleregulationproject.fleet;

import com.example.vehicleregulationproject.shared.Coordinates;
import java.util.UUID;

public record DepotDto(
        UUID id,
        String name,
        Coordinates coordinates
) {}