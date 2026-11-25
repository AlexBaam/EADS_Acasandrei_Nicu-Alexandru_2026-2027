package com.example.vehicleregulationproject.scenario.internal;

import com.example.vehicleregulationproject.scenario.ScenarioDto;
import com.example.vehicleregulationproject.scenario.ScenarioRequest;
import com.example.vehicleregulationproject.scenario.ScenarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.UUID;

/** Scenarios = "which vehicles serve which deliveries" – the input of an optimization job. */
@Tag(name = "Scenarios")
@RestController
@RequestMapping("/api/scenarios")
@PreAuthorize("hasRole('ADMIN')")
public class ScenarioController {

    private final ScenarioService scenarioService;

    public ScenarioController(ScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    @GetMapping
    public List<ScenarioDto> getAll() {
        return scenarioService.getAllScenarios();
    }

    @GetMapping("/{id}")
    public ScenarioDto get(@PathVariable UUID id) {
        return scenarioService.getScenario(id);
    }

    @Operation(summary = "Create a scenario from existing vehicle and delivery ids")
    @PostMapping
    public ResponseEntity<ScenarioDto> create(@Valid @RequestBody ScenarioRequest request) {
        ScenarioDto created = scenarioService.createScenario(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ScenarioDto update(@PathVariable UUID id, @Valid @RequestBody ScenarioRequest request) {
        return scenarioService.updateScenario(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        scenarioService.deleteScenario(id);
        return ResponseEntity.noContent().build();
    }
}
