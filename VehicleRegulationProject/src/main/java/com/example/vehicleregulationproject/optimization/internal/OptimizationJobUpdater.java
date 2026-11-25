package com.example.vehicleregulationproject.optimization.internal;

import com.example.vehicleregulationproject.optimization.JobStatus;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationAcknowledgedMessage;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationSolvedMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Applies the worker's messages to the job. Written to be IDEMPOTENT and order-tolerant,
 * because Kafka delivers "at least once" (a message can arrive twice) and acks and solutions
 * travel on different topics (a solution can overtake its ack):
 *   - an ack only moves PENDING -> ACKNOWLEDGED, never back from COMPLETED/FAILED
 *   - a solution for an already finished job is ignored
 */
@Service
public class OptimizationJobUpdater {

    private static final Logger log = LoggerFactory.getLogger(OptimizationJobUpdater.class);

    private final OptimizationJobRepository jobRepository;
    private final ObjectMapper objectMapper;

    public OptimizationJobUpdater(OptimizationJobRepository jobRepository, ObjectMapper objectMapper) {
        this.jobRepository = jobRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void markAcknowledged(OptimizationAcknowledgedMessage ack) {
        jobRepository.findById(ack.jobId()).ifPresentOrElse(job -> {
            if (job.getStatus() == JobStatus.PENDING) {
                job.setStatus(JobStatus.ACKNOWLEDGED);
                job.setAcknowledgedAt(ack.receivedAt());
                job.setWorkerId(ack.workerId());
                log.info("Job {} acknowledged by {}", job.getId(), ack.workerId());
            }
        }, () -> log.warn("Ack for unknown job {} ignored", ack.jobId()));
    }

    @Transactional
    public void complete(OptimizationSolvedMessage solution) {
        jobRepository.findById(solution.jobId()).ifPresentOrElse(job -> {
            if (job.getStatus() == JobStatus.COMPLETED || job.getStatus() == JobStatus.FAILED) {
                log.info("Duplicate result for finished job {} ignored", job.getId());
                return;
            }
            job.setWorkerId(solution.workerId());
            job.setCompletedAt(solution.finishedAt());
            if ("COMPLETED".equals(solution.status())) {
                job.setStatus(JobStatus.COMPLETED);
                job.setSolutionJson(toJson(solution));
                log.info("Job {} completed: {} routes, {} km", job.getId(),
                        solution.routes().size(), solution.totalDistanceKm());
            } else {
                job.setStatus(JobStatus.FAILED);
                job.setFailureReason(solution.failureReason());
                log.warn("Job {} failed: {}", job.getId(), solution.failureReason());
            }
        }, () -> log.warn("Result for unknown job {} ignored", solution.jobId()));
    }

    private String toJson(OptimizationSolvedMessage solution) {
        try {
            return objectMapper.writeValueAsString(solution);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
