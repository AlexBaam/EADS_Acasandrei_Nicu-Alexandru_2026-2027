package com.example.vehicleregulationproject.optimization.internal;

import com.example.vehicleregulationproject.optimization.*;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationRequestedMessage;
import com.example.vehicleregulationproject.scenario.ScenarioDto;
import com.example.vehicleregulationproject.scenario.ScenarioService;
import com.example.vehicleregulationproject.shared.ResourceNotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OptimizationServiceImpl implements OptimizationService {

    private final OptimizationJobRepository jobRepository;
    private final ScenarioService scenarioService;
    private final ProblemBuilder problemBuilder;
    private final ApplicationEventPublisher events;
    private final ObjectMapper objectMapper;

    public OptimizationServiceImpl(OptimizationJobRepository jobRepository, ScenarioService scenarioService,
                                   ProblemBuilder problemBuilder, ApplicationEventPublisher events,
                                   ObjectMapper objectMapper) {
        this.jobRepository = jobRepository;
        this.scenarioService = scenarioService;
        this.problemBuilder = problemBuilder;
        this.events = events;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public OptimizationJobDto submit(SubmitOptimizationRequest request) {
        ScenarioDto scenario = scenarioService.getScenario(request.scenarioId());   // 404 if unknown
        UUID jobId = UUID.randomUUID();
        OptimizationRequestedMessage message = problemBuilder.build(jobId, scenario, request.simulateFailure()); // 400 if invalid

        OptimizationJobEntity job = jobRepository.save(new OptimizationJobEntity(jobId, scenario.id()));

        // Picked up by OptimizationRequestPublisher AFTER this transaction commits
        events.publishEvent(message);
        return toDto(job);
    }

    @Override
    public OptimizationJobDto getJob(UUID jobId) {
        return toDto(findOrThrow(jobId));
    }

    @Override
    public OptimizationSolutionDto getSolution(UUID jobId) {
        OptimizationJobEntity job = findOrThrow(jobId);
        if (job.getStatus() != JobStatus.COMPLETED) {
            throw new IllegalStateException("Job " + jobId + " has no solution, its status is " + job.getStatus());
        }
        try {
            return objectMapper.readValue(job.getSolutionJson(), OptimizationSolutionDto.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Stored solution of job " + jobId + " is unreadable", e);
        }
    }

    private OptimizationJobEntity findOrThrow(UUID jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Optimization job not found with id: " + jobId));
    }

    private OptimizationJobDto toDto(OptimizationJobEntity j) {
        return new OptimizationJobDto(j.getId(), j.getScenarioId(), j.getStatus(), j.getCreatedAt(),
                j.getAcknowledgedAt(), j.getCompletedAt(), j.getWorkerId(), j.getFailureReason());
    }
}
