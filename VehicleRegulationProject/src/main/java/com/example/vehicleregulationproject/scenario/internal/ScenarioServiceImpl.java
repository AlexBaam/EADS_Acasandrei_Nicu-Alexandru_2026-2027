package com.example.vehicleregulationproject.scenario.internal;

import com.example.vehicleregulationproject.delivery.DeliveryService;
import com.example.vehicleregulationproject.fleet.VehicleService;
import com.example.vehicleregulationproject.scenario.ScenarioDto;
import com.example.vehicleregulationproject.scenario.ScenarioRequest;
import com.example.vehicleregulationproject.scenario.ScenarioService;
import com.example.vehicleregulationproject.shared.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ScenarioServiceImpl implements ScenarioService {

    private final ScenarioRepository scenarioRepository;
    // Public APIs of other modules, used only to check that the ids exist
    private final VehicleService vehicleService;
    private final DeliveryService deliveryService;

    public ScenarioServiceImpl(ScenarioRepository scenarioRepository,
                               VehicleService vehicleService,
                               DeliveryService deliveryService) {
        this.scenarioRepository = scenarioRepository;
        this.vehicleService = vehicleService;
        this.deliveryService = deliveryService;
    }

    @Override
    public List<ScenarioDto> getAllScenarios() {
        return scenarioRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public ScenarioDto getScenario(UUID id) {
        return toDto(findOrThrow(id));
    }

    @Override
    @Transactional
    public ScenarioDto createScenario(ScenarioRequest request) {
        validateReferences(request);
        ScenarioEntity scenario = new ScenarioEntity(request.name());
        scenario.setVehicleIds(new HashSet<>(request.vehicleIds()));
        scenario.setDeliveryIds(new HashSet<>(request.deliveryIds()));
        return toDto(scenarioRepository.save(scenario));
    }

    @Override
    @Transactional
    public ScenarioDto updateScenario(UUID id, ScenarioRequest request) {
        ScenarioEntity scenario = findOrThrow(id);
        validateReferences(request);
        scenario.setName(request.name());
        scenario.getVehicleIds().clear();
        scenario.getVehicleIds().addAll(request.vehicleIds());
        scenario.getDeliveryIds().clear();
        scenario.getDeliveryIds().addAll(request.deliveryIds());
        return toDto(scenarioRepository.save(scenario));
    }

    @Override
    @Transactional
    public void deleteScenario(UUID id) {
        scenarioRepository.delete(findOrThrow(id));
    }

    /** Throws ResourceNotFoundException (404) for the first unknown vehicle or delivery id. */
    private void validateReferences(ScenarioRequest request) {
        request.vehicleIds().forEach(vehicleService::getVehicleById);
        request.deliveryIds().forEach(deliveryService::getDeliveryById);
    }

    private ScenarioEntity findOrThrow(UUID id) {
        return scenarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scenario not found with id: " + id));
    }

    private ScenarioDto toDto(ScenarioEntity s) {
        return new ScenarioDto(s.getId(), s.getName(), Set.copyOf(s.getVehicleIds()), Set.copyOf(s.getDeliveryIds()));
    }
}
