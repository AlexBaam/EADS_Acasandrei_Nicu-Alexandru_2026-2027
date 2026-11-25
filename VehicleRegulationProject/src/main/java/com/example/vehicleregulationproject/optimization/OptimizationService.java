package com.example.vehicleregulationproject.optimization;

import java.util.UUID;

/** Public API of the optimization module. */
public interface OptimizationService {

    /** Saves a PENDING job and (after commit) publishes the request to Kafka. Returns immediately. */
    OptimizationJobDto submit(SubmitOptimizationRequest request);

    OptimizationJobDto getJob(UUID jobId);

    /** @throws IllegalStateException if the job has no solution (yet) */
    OptimizationSolutionDto getSolution(UUID jobId);
}
