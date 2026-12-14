-- Lab 7 (Kafka + OptimizationWorker) was removed from the project.
-- V5 stays in place because Flyway has already applied it on existing databases;
-- deleting an applied migration file would make Flyway's validation fail at startup.
-- This migration removes the table it created instead.
DROP TABLE IF EXISTS optimization_jobs;
