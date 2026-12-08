# OptimizationWorker

Second application of the VROS project (Lab 7). It consumes optimization requests from Kafka,
solves the Capacitated Vehicle Routing Problem with a greedy nearest-neighbour heuristic and
publishes an acknowledgment and the solution back to Kafka. It has no REST API and no database.

```bash
# from VehicleRegulationProject: start Kafka (+ Keycloak, Kafka UI)
docker compose up -d
# from this folder
./mvnw spring-boot:run
./mvnw test          # solver, retry/dead-letter and async tests on an embedded Kafka (no Docker needed)
```

Lab 7 Advanced: jobs are solved in the background on a thread pool (`worker.async.pool-size`, default 2)
while the listener keeps reading requests; progress is published to `vros.optimization.progress`;
a busy worker logs a `[stats]` line with throughput and Kafka metrics every 30 s.

Run a **second instance** (it joins the same consumer group and takes over some partitions):
```bash
./mvnw -q spring-boot:run            # in another terminal, while the first one is running
```
Demo mode (each job takes ~4 s, so parallelism and progress are visible):
```bash
WORKER_SOLVER_SIMULATEDDELAYMS=4000 ./mvnw -q spring-boot:run
```

Design, message formats and the test walkthrough: `../VehicleRegulationProject/docs/MESSAGING.md`.
