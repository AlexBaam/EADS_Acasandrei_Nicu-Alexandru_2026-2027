package com.example.optimizationworker.messaging;

import com.example.optimizationworker.solver.NearestNeighbourSolver;
import com.example.optimizationworker.solver.SolverResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Consumer of vros.optimization.requests. For each request:
 *   1. ACK      -> vros.optimization.acks       (only on the first attempt)
 *   2. validate -> InvalidProblemException goes straight to the DLT
 *   3. SOLVE    -> nearest-neighbour heuristic
 *   4. RESULT   -> vros.optimization.solutions
 * Any exception is handled by the DefaultErrorHandler (retry, then dead-letter).
 */
@Component
public class OptimizationRequestListener {

    private static final Logger log = LoggerFactory.getLogger(OptimizationRequestListener.class);

    private final NearestNeighbourSolver solver;
    private final ResultPublisher publisher;
    private final WorkerIdentity worker;

    /** How many times each job was attempted – visible in logs and checked by the retry test. */
    private final Map<UUID, AtomicInteger> attempts = new ConcurrentHashMap<>();

    public OptimizationRequestListener(NearestNeighbourSolver solver, ResultPublisher publisher, WorkerIdentity worker) {
        this.solver = solver;
        this.publisher = publisher;
        this.worker = worker;
    }

    @KafkaListener(topics = "${worker.topics.requests}")
    public void onRequest(OptimizationRequestedMessage request) {
        int attempt = attempts.computeIfAbsent(request.jobId(), id -> new AtomicInteger()).incrementAndGet();
        log.info("Job {} (scenario '{}'): attempt {}, {} vehicles, {} deliveries", request.jobId(),
                request.scenarioName(), attempt, request.vehicles().size(), request.deliveries().size());

        if (attempt == 1) {
            publisher.acknowledge(new OptimizationAcknowledgedMessage(request.jobId(), worker.id(), Instant.now()));
        }

        if (request.simulateFailure()) {
            // Test hook: behaves like a TRANSIENT error (e.g. a dependency is down), so it is retried
            throw new IllegalStateException("Simulated failure on attempt " + attempt);
        }
        if (request.vehicles().isEmpty()) {
            throw new InvalidProblemException("Job " + request.jobId() + " has no vehicles");
        }

        long start = System.currentTimeMillis();
        SolverResult result = solver.solve(request.depot(), request.vehicles(), request.deliveries());
        long millis = System.currentTimeMillis() - start;

        publisher.publishSolution(new OptimizationSolvedMessage(
                request.jobId(),
                request.scenarioId(),
                "COMPLETED",
                worker.id(),
                result.totalDistanceKm(),
                result.routes().stream()
                        .map(r -> new OptimizationSolvedMessage.Route(r.vehicleId(), r.deliveryIds(), r.load(), r.distanceKm()))
                        .toList(),
                result.unassignedDeliveryIds(),
                millis,
                null,
                Instant.now()));

        log.info("Job {} solved in {} ms: {} routes, {} km, {} unassigned", request.jobId(), millis,
                result.routes().size(), result.totalDistanceKm(), result.unassignedDeliveryIds().size());
    }

    public int attemptsFor(UUID jobId) {
        AtomicInteger counter = attempts.get(jobId);
        return counter == null ? 0 : counter.get();
    }
}
