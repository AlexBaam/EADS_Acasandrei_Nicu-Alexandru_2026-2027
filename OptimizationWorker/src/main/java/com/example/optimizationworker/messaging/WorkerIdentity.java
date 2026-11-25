package com.example.optimizationworker.messaging;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;

/** A readable id for this worker instance ("pid@hostname"), sent in acks and solutions. */
@Component
public class WorkerIdentity {

    private final String id = "worker-" + ManagementFactory.getRuntimeMXBean().getName();

    public String id() {
        return id;
    }
}
