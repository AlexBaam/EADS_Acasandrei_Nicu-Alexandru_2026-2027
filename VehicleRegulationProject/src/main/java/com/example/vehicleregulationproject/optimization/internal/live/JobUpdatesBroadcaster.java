package com.example.vehicleregulationproject.optimization.internal.live;

import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationAcknowledgedMessage;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationProgressMessage;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationRequestedMessage;
import com.example.vehicleregulationproject.optimization.internal.messaging.OptimizationSolvedMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;

/**
 * Pushes every job change to the STOMP destinations:
 *   /topic/optimization/jobs            all jobs (the live page)
 *   /topic/optimization/jobs/{jobId}    one job (a client that follows only its own job)
 *
 * Where the updates come from:
 *   PENDING                   VROS, right after the job row is committed (same event the Kafka publisher uses)
 *   ACKNOWLEDGED              ack topic, after the job row is updated
 *   RUNNING (STARTED/SOLVING) worker progress topic
 *   COMPLETED / FAILED        solutions topic, after the solution is SAVED, so a client that reacts
 *                             by calling GET /jobs/{id}/solution always finds it
 */
@Component
public class JobUpdatesBroadcaster {

    private static final Logger log = LoggerFactory.getLogger(JobUpdatesBroadcaster.class);
    private static final String ALL_JOBS = "/topic/optimization/jobs";

    private final SimpMessagingTemplate stomp;

    public JobUpdatesBroadcaster(SimpMessagingTemplate stomp) {
        this.stomp = stomp;
    }

    @TransactionalEventListener   // AFTER_COMMIT of OptimizationServiceImpl.submit()
    public void submitted(OptimizationRequestedMessage request) {
        send(new JobUpdate(request.jobId(), "PENDING", 0,
                "Submitted (scenario '" + request.scenarioName() + "')", null, Instant.now().toString()));
    }

    public void acknowledged(OptimizationAcknowledgedMessage ack) {
        send(new JobUpdate(ack.jobId(), "ACKNOWLEDGED", 0, "Received by the worker", ack.workerId(),
                ack.receivedAt().toString()));
    }

    public void progress(OptimizationProgressMessage progress) {
        send(new JobUpdate(progress.jobId(), "RUNNING", progress.percent(), progress.message(),
                progress.workerId(), progress.timestamp().toString()));
    }

    public void finished(OptimizationSolvedMessage solution) {
        boolean completed = "COMPLETED".equals(solution.status());
        String message = completed
                ? solution.routes().size() + " routes, " + solution.totalDistanceKm() + " km, "
                  + solution.computationMillis() + " ms"
                : solution.failureReason();
        send(new JobUpdate(solution.jobId(), solution.status(), completed ? 100 : 0, message,
                solution.workerId(), Instant.now().toString()));
    }

    private void send(JobUpdate update) {
        try {
            stomp.convertAndSend(ALL_JOBS, update);
            stomp.convertAndSend(ALL_JOBS + "/" + update.jobId(), update);
        } catch (RuntimeException e) {
            // a live view must never break the real processing
            log.warn("Could not broadcast update of job {}: {}", update.jobId(), e.getMessage());
        }
    }
}
