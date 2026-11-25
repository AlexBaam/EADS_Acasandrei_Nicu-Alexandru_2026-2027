# OptimizationWorker

Second application of the VROS project (Lab 7). It consumes optimization requests from Kafka,
solves the Capacitated Vehicle Routing Problem with a greedy nearest-neighbour heuristic and
publishes an acknowledgment and the solution back to Kafka. It has no REST API and no database.

```bash
# from VehicleRegulationProject: start Kafka (+ Keycloak, Kafka UI)
docker compose up -d
# from this folder
./mvnw spring-boot:run
./mvnw test          # solver unit test + retry/dead-letter test on an embedded Kafka (no Docker needed)
```

Design, message formats and the test walkthrough: `../VehicleRegulationProject/docs/MESSAGING.md`.
