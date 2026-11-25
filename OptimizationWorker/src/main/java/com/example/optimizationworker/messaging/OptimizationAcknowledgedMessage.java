package com.example.optimizationworker.messaging;

import java.time.Instant;
import java.util.UUID;

/** Topic vros.optimization.acks: "I received job X". */
public record OptimizationAcknowledgedMessage(UUID jobId, String workerId, Instant receivedAt) {}
