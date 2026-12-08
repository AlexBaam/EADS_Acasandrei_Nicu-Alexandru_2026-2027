package com.example.optimizationworker.processing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.Semaphore;

/**
 * Limits how many jobs this worker holds at once (running + waiting for a thread).
 *
 * The listener calls acquire() before handing a job to the thread pool. While a slot is free it
 * returns at once, so the listener goes straight back to Kafka for the next request (that is the
 * "accept additional messages while an optimization is running" part). When all slots are taken
 * it blocks: the worker stops pulling records, they wait in Kafka, and other workers in the same
 * consumer group keep consuming their partitions. Nothing is rejected or lost.
 */
@Component
public class SolverSlots {

    private static final Logger log = LoggerFactory.getLogger(SolverSlots.class);

    private final Semaphore slots;
    private final int capacity;

    public SolverSlots(@Value("${worker.async.pool-size}") int poolSize,
                       @Value("${worker.async.max-waiting}") int maxWaiting) {
        this.capacity = poolSize + maxWaiting;
        this.slots = new Semaphore(capacity);
    }

    public void acquire(UUID jobId) throws InterruptedException {
        if (!slots.tryAcquire()) {
            log.info("All {} solver slots busy – job {} waits (records stay in Kafka meanwhile)", capacity, jobId);
            slots.acquire();
        }
    }

    public void release() {
        slots.release();
    }

    public int inUse() {
        return capacity - slots.availablePermits();
    }

    public int capacity() {
        return capacity;
    }
}
