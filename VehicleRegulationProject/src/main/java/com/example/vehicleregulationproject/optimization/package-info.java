/**
 * Optimization module (Lab 7): turns a scenario into an optimization JOB, sends it to the
 * OptimizationWorker through Kafka, and stores the acknowledgment and the solution it gets back.
 * It reads data through the public APIs of scenario, fleet, delivery and customer.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Optimization",
        allowedDependencies = {"scenario", "fleet", "delivery", "customer", "shared"}
)
package com.example.vehicleregulationproject.optimization;
