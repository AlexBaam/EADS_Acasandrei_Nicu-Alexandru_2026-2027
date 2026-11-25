package com.example.vehicleregulationproject.optimization;

/**
 * Lifecycle of an optimization job:
 *   PENDING       saved in VROS, request published to Kafka
 *   ACKNOWLEDGED  a worker confirmed it received the request
 *   COMPLETED     the worker sent back a solution
 *   FAILED        the worker gave up (retries exhausted -> dead-letter topic)
 */
public enum JobStatus { PENDING, ACKNOWLEDGED, COMPLETED, FAILED }
