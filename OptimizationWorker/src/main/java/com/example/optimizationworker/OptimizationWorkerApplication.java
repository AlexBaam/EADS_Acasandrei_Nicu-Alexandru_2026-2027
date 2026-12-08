package com.example.optimizationworker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * OptimizationWorker: a separate application (separate JVM, separately deployable and scalable)
 * that solves Vehicle Routing Problems. It knows nothing about VROS's database or REST API;
 * the only thing the two applications share is Kafka and the JSON shape of its messages.
 *
 * @EnableAsync      -> @Async methods run on the "optimizationExecutor" thread pool (Lab 7 Advanced)
 * @EnableScheduling -> WorkerStats logs throughput + Kafka metrics periodically
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class OptimizationWorkerApplication {
    public static void main(String[] args) {
        SpringApplication.run(OptimizationWorkerApplication.class, args);
    }
}
