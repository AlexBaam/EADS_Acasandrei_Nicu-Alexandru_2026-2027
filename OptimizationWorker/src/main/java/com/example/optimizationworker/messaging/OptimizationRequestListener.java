package com.example.optimizationworker.messaging;

import com.example.optimizationworker.processing.OptimizationTask;
import com.example.optimizationworker.processing.SolverSlots;
import com.example.optimizationworker.processing.WorkerStats;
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
 *   3. hand the job to the background thread pool (OptimizationTask, @Async) and RETURN at once,
 *      so the listener can take the next request while the previous one is still being solved
 *      (Lab 7 Advanced). SolverSlots limits how many jobs this worker holds at once.
 *
 * Anything thrown HERE is handled by the DefaultErrorHandler (retry, then dead-letter). Failures
 * on the solver thread are dead-lettered by OptimizationTask itself.
 *
 * id = "optimization-requests" names the listener container (WorkerStats reads its partitions and
 * metrics). idIsGroup = false keeps the consumer group "optimization-workers" from the properties.
 */
@Component
public class OptimizationRequestListener {

    private static final Logger log = LoggerFactory.getLogger(OptimizationRequestListener.class);

    private final OptimizationTask task;
    private final SolverSlots slots;
    private final ResultPublisher publisher;
    private final WorkerIdentity worker;
    private final WorkerStats stats;

    /** How many times each job was attempted – visible in logs and checked by the retry test. */
    private final Map<UUID, AtomicInteger> attempts = new ConcurrentHashMap<>();

    public OptimizationRequestListener(OptimizationTask task, SolverSlots slots, ResultPublisher publisher,
                                       WorkerIdentity worker, WorkerStats stats) {
        this.task = task;
        this.slots = slots;
        this.publisher = publisher;
        this.worker = worker;
        this.stats = stats;
    }

    @KafkaListener(id = WorkerStats.REQUEST_LISTENER_ID, idIsGroup = false, topics = "${worker.topics.requests}")
    public void onRequest(OptimizationRequestedMessage request) throws InterruptedException {
        int attempt = attempts.computeIfAbsent(request.jobId(), id -> new AtomicInteger()).incrementAndGet();
        log.info("Job {} (scenario '{}'): attempt {}, {} vehicles, {} deliveries", request.jobId(),
                request.scenarioName(), attempt, request.vehicles().size(), request.deliveries().size());

        if (attempt == 1) {
            stats.received();
            publisher.acknowledge(new OptimizationAcknowledgedMessage(request.jobId(), worker.id(), Instant.now()));
        }

        if (request.simulateFailure()) {
            // Test hook: behaves like a TRANSIENT error (e.g. a dependency is down), so it is retried
            throw new IllegalStateException("Simulated failure on attempt " + attempt);
        }
        if (request.vehicles().isEmpty()) {
            throw new InvalidProblemException("Job " + request.jobId() + " has no vehicles");
        }

        slots.acquire(request.jobId());          // blocks only when the worker is full (back-pressure)
        try {
            task.solve(request).whenComplete((ignored, error) -> slots.release());
        } catch (RuntimeException rejected) {    // e.g. TaskRejectedException: pool shut down
            slots.release();
            throw rejected;                      // -> retried by the error handler
        }
        log.info("Job {} handed to the solver pool ({}/{} slots in use)", request.jobId(), slots.inUse(), slots.capacity());
    }

    public int attemptsFor(UUID jobId) {
        AtomicInteger counter = attempts.get(jobId);
        return counter == null ? 0 : counter.get();
    }
}
