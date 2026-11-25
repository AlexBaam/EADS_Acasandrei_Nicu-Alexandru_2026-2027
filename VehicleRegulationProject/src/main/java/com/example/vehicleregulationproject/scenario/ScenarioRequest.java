package com.example.vehicleregulationproject.scenario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

/**
 * Body of POST/PUT /api/scenarios. Bean Validation rejects bad input with 400 before any code runs.
 * Ids are checked against the fleet and delivery modules by ScenarioServiceImpl (404 if unknown).
 */
public record ScenarioRequest(
        @NotBlank @Size(max = 150) String name,
        @NotEmpty(message = "a scenario needs at least one vehicle") Set<UUID> vehicleIds,
        @NotEmpty(message = "a scenario needs at least one delivery") Set<UUID> deliveryIds
) {}
