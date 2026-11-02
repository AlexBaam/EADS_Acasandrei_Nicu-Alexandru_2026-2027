package com.example.vehicleregulationproject.domain.scenario;

import java.util.Set;
import java.util.UUID;

public record ScenarioDto(
        UUID id,
        String name,
        Set<UUID> vehicleIds,
        Set<UUID> deliveryIds
) {}