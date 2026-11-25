package com.example.vehicleregulationproject.optimization.internal.messaging;

import java.time.Instant;
import java.util.UUID;

/** Topic vros.optimization.acks   (Worker -> VROS): "I received job X and started on it". */
public record OptimizationAcknowledgedMessage(UUID jobId, String workerId, Instant receivedAt) {}
