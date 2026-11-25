package com.example.vehicleregulationproject.optimization;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Body of POST /api/optimization/jobs.
 * simulateFailure = true makes the worker throw on purpose, to show retries and the dead-letter topic.
 */
public record SubmitOptimizationRequest(@NotNull UUID scenarioId, boolean simulateFailure) {}
