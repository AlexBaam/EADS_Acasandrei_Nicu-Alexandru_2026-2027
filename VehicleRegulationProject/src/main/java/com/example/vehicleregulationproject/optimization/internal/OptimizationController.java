package com.example.vehicleregulationproject.optimization.internal;

import com.example.vehicleregulationproject.optimization.OptimizationJobDto;
import com.example.vehicleregulationproject.optimization.OptimizationService;
import com.example.vehicleregulationproject.optimization.OptimizationSolutionDto;
import com.example.vehicleregulationproject.optimization.SubmitOptimizationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

/**
 * Asynchronous request-reply over HTTP:
 *   POST   /api/optimization/jobs                -> 202 Accepted + Location of the job (no waiting!)
 *   GET    /api/optimization/jobs/{id}           -> status: PENDING / ACKNOWLEDGED / COMPLETED / FAILED
 *   GET    /api/optimization/jobs/{id}/solution  -> routes (409 Conflict while not COMPLETED)
 */
@Tag(name = "Optimization jobs")
@RestController
@RequestMapping("/api/optimization/jobs")
@PreAuthorize("hasRole('ADMIN')")
public class OptimizationController {

    private final OptimizationService optimizationService;

    public OptimizationController(OptimizationService optimizationService) {
        this.optimizationService = optimizationService;
    }

    @Operation(summary = "Submit a scenario for optimization (returns at once, the worker solves it in the background)")
    @PostMapping
    public ResponseEntity<OptimizationJobDto> submit(@Valid @RequestBody SubmitOptimizationRequest request) {
        OptimizationJobDto job = optimizationService.submit(request);
        return ResponseEntity
                .accepted()
                .location(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(job.id()))
                .body(job);
    }

    @Operation(summary = "Status of an optimization job")
    @GetMapping("/{jobId}")
    public OptimizationJobDto getJob(@PathVariable UUID jobId) {
        return optimizationService.getJob(jobId);
    }

    @Operation(summary = "Solution of a COMPLETED job (409 if not finished)")
    @GetMapping("/{jobId}/solution")
    public OptimizationSolutionDto getSolution(@PathVariable UUID jobId) {
        return optimizationService.getSolution(jobId);
    }
}
