package com.example.vehicleregulationproject.scenario;

import java.util.List;
import java.util.UUID;

/**
 * Public API of the scenario module: a named set of vehicles and deliveries to be planned together.
 */
public interface ScenarioService {
    List<ScenarioDto> getAllScenarios();
    ScenarioDto getScenario(UUID id);
    ScenarioDto createScenario(ScenarioRequest request);
    ScenarioDto updateScenario(UUID id, ScenarioRequest request);
    void deleteScenario(UUID id);
}
