package com.example.vehicleregulationproject.domain.depot;

import com.example.vehicleregulationproject.common.Coordinates;
import java.util.UUID;

public record DepotDto(
        UUID id,
        String name,
        Coordinates coordinates
) {}