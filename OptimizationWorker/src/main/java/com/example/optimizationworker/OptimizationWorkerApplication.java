package com.example.optimizationworker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OptimizationWorker: a separate application (separate JVM, separately deployable and scalable)
 * that solves Vehicle Routing Problems. It knows nothing about VROS's database or REST API;
 * the only thing the two applications share is Kafka and the JSON shape of three messages.
 */
@SpringBootApplication
public class OptimizationWorkerApplication {
    public static void main(String[] args) {
        SpringApplication.run(OptimizationWorkerApplication.class, args);
    }
}
