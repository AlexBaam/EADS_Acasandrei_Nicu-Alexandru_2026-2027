package com.example.optimizationworker.processing;

import com.example.optimizationworker.messaging.OptimizationProgressMessage;
import com.example.optimizationworker.messaging.OptimizationRequestedMessage;
import com.example.optimizationworker.messaging.OptimizationSolvedMessage;
import com.example.optimizationworker.messaging.ResultPublisher;
import com.example.optimizationworker.messaging.WorkerIdentity;
import com.example.optimizationworker.solver.NearestNeighbourSolver;
import com.example.optimizationworker.solver.SolverResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

/**
 * Lab 7 Advanced: the optimization runs in the BACKGROUND, on the "optimizationExecutor" pool.
 *
 * @Async works through a Spring proxy: when the listener calls solve(...), the proxy only puts the
 * call on the thread pool and immediately returns a CompletableFuture. That is why this is a
 * separate bean – calling an @Async method from inside the same class would bypass the proxy and
 * run synchronously.
 *
 * Failures here happen AFTER the Kafka listener has returned, so the Kafka error handler cannot
 * retry them. They are forwarded to the dead-letter topic by hand, and DeadLetterListener marks the
 * job FAILED, the same as for failures inside the listener.
 */
@Component
public class OptimizationTask {

    private static final Logger log = LoggerFactory.getLogger(OptimizationTask.class);

    private final NearestNeighbourSolver solver;
    private final ResultPublisher publisher;
    private final WorkerIdentity worker;
    private final WorkerStats stats;
    private final long simulatedDelayMs;

    public OptimizationTask(NearestNeighbourSolver solver, ResultPublisher publisher, WorkerIdentity worker,
                            WorkerStats stats,
                            @Value("${worker.solver.simulated-delay-ms:0}") long simulatedDelayMs) {
        this.solver = solver;
        this.publisher = publisher;
        this.worker = worker;
        this.stats = stats;
        this.simulatedDelayMs = simulatedDelayMs;
    }

    @Async("optimizationExecutor")
    public CompletableFuture<Void> solve(OptimizationRequestedMessage request) {
        stats.started();
        long start = System.currentTimeMillis();
        try {
            log.info("Job {} started on thread {}", request.jobId(), Thread.currentThread().getName());
            progress(request, "STARTED", 0, "Solver thread " + Thread.currentThread().getName() + " started");

            int deliveries = Math.max(1, request.deliveries().size());
            SolverResult result = solver.solve(request.depot(), request.vehicles(), request.deliveries(),
                    (placed, total) -> {
                        pause(simulatedDelayMs / deliveries);   // demo only: makes a tiny problem take visible time
                        progress(request, "SOLVING", placed * 100 / Math.max(1, total),
                                placed + " of " + total + " deliveries placed");
                    });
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

            stats.completed(millis);
            log.info("Job {} solved in {} ms: {} routes, {} km, {} unassigned", request.jobId(), millis,
                    result.routes().size(), result.totalDistanceKm(), result.unassignedDeliveryIds().size());
        } catch (Exception e) {
            stats.failed();
            log.error("Job {} failed on the solver thread, sending it to the dead-letter topic", request.jobId(), e);
            publisher.forwardToDeadLetter(request, e);
        } finally {
            stats.finished();
        }
        return CompletableFuture.completedFuture(null);
    }

    private void progress(OptimizationRequestedMessage request, String stage, int percent, String message) {
        publisher.publishProgress(new OptimizationProgressMessage(request.jobId(), worker.id(), stage, percent,
                message, Instant.now()));
    }

    private static void pause(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while solving", e);
        }
    }
}
