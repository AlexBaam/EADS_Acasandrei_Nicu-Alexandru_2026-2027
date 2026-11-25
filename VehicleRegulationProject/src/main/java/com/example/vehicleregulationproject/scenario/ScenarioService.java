package com.example.vehicleregulationproject.scenario;

import java.util.List;
import java.util.UUID;

/**
 * Public API of the scenario module. The optimization module uses getScenario(...) to find out
 * which vehicles and deliveries belong to the problem it has to solve.
 */
public interface ScenarioService {
    List<ScenarioDto> getAllScenarios();
    ScenarioDto getScenario(UUID id);
    ScenarioDto createScenario(ScenarioRequest request);
    ScenarioDto updateScenario(UUID id, ScenarioRequest request);
    void deleteScenario(UUID id);
}
