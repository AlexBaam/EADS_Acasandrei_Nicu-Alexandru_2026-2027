# Messaging: VROS ⇄ OptimizationWorker over Kafka (Lab 7)

## 1. Why a message broker?

Solving a routing problem can take seconds to minutes. If the REST call waited for the solver:
the HTTP request would time out, VROS threads would be blocked, and VROS could not scale the
solving work separately. Instead VROS **hands the work to another application through Kafka**
and returns immediately:

```
 Client            VROS (REST API + DB)                   Kafka                      OptimizationWorker
   │ POST /api/optimization/jobs │                           │                               │
   │────────────────────────────>│ save job PENDING          │                               │
   │<──── 202 Accepted + Location│ after commit: publish ───>│ vros.optimization.requests ──>│ consume
   │                             │                           │                               │ ack
   │                             │<── consume ───────────────│<── vros.optimization.acks ────│
   │                             │ job ACKNOWLEDGED          │                               │ solve (nearest neighbour)
   │                             │<── consume ───────────────│<── vros.optimization.solutions│ publish routes
   │ GET /jobs/{id}  → COMPLETED │ job COMPLETED + solution  │                               │
   │ GET /jobs/{id}/solution ───>│                           │                               │
```

Benefits: **temporal decoupling** (the worker can be down; requests wait in Kafka and are processed
when it comes back), **load levelling** (a burst of jobs queues up instead of overloading anyone),
**independent scaling and deployment** (more workers without touching VROS).

## 2. Kafka concepts used

| Concept | Meaning | In VROS |
|---|---|---|
| **Broker** | Server that stores messages | `vros-kafka` container, port 9092 (KRaft mode, no ZooKeeper) |
| **Topic** | Named, append-only log of messages | `vros.optimization.requests`, `.acks`, `.solutions`, `requests.DLT` |
| **Partition** | A topic is split into partitions; order is guaranteed only *inside* one | 3 per topic |
| **Key** | Decides the partition (same key → same partition → same order) | requests: scenario id; acks/solutions: job id |
| **Offset** | Position of a message in a partition; a consumer commits how far it got | handled by Spring Kafka |
| **Consumer group** | Consumers sharing a group id split the partitions: each message is processed by ONE member | `optimization-workers`, `vros-api` |
| **Producer / Consumer** | Writes / reads messages | `KafkaTemplate` / `@KafkaListener` |

Kafka keeps messages after they are read (default 7 days) – unlike a classic queue, several
groups can read the same topic independently, and a message can be re-read.

## 3. Message contracts (JSON)

On the wire every message is **JSON text** (String serializer). Each application has its **own**
Java records with the same shape – they share no code, only the contract. Adding an optional field
is backward compatible; renaming/removing one is a breaking change for the other side.

`vros.optimization.requests` – a self-contained snapshot, the worker needs nothing else:
```json
{ "jobId": "…", "scenarioId": "…", "scenarioName": "Monday Iasi", "requestedAt": "2026-11-25T13:40:00Z",
  "depot": { "latitude": 47.1585, "longitude": 27.6014 },
  "vehicles":   [ { "id": "…", "name": "Ford Transit Van", "capacity": 1500.0 } ],
  "deliveries": [ { "id": "…", "customerId": "…", "latitude": 47.17, "longitude": 27.57, "quantity": 12.5 } ],
  "simulateFailure": false }
```
`vros.optimization.acks`: `{ "jobId", "workerId", "receivedAt" }`

`vros.optimization.solutions`:
```json
{ "jobId": "…", "scenarioId": "…", "status": "COMPLETED", "workerId": "worker-1234@host",
  "totalDistanceKm": 18.734,
  "routes": [ { "vehicleId": "…", "deliveryIds": ["…", "…"], "load": 412.5, "distanceKm": 18.734 } ],
  "unassignedDeliveryIds": [], "computationMillis": 2, "failureReason": null, "finishedAt": "…" }
```

## 4. The solver: greedy nearest neighbour (Capacitated VRP)

Vehicles with a capacity start and end at one depot; each delivery has a location and a quantity.
Goal: serve deliveries without exceeding any capacity, with a short total distance. Finding the
optimum is NP-hard, so the worker uses a heuristic (`NearestNeighbourSolver`):

1. Take the vehicles from the largest capacity to the smallest.
2. For the current vehicle, start at the depot; repeatedly drive to the **nearest** unserved
   delivery that still **fits** in the remaining capacity.
3. When nothing fits, return to the depot and continue with the next vehicle.
4. Deliveries left at the end are reported as `unassignedDeliveryIds`.

Distances are great-circle (haversine) kilometres. Complexity O(V·D²). It is fast and simple but
not optimal: it never reconsiders an early choice, so the last legs of a route can be long.
Improvements (later labs): 2-opt, savings algorithm, OR-Tools/Timefold.

## 5. Reliability

**At-least-once delivery.** A message can be delivered more than once (e.g. after a crash before
the offset commit). So handlers are **idempotent**: VROS ignores an ack for a job that is no longer
PENDING and a result for a job that is already COMPLETED/FAILED. Acks and solutions are on
different topics, so a solution may even arrive before its ack – handled the same way.

**The worker waits for its sends** (`send(...).get()`): if publishing the solution fails, the
request is retried instead of being committed with its result lost.

**Retry + Dead-Letter Topic (DLT)** – `WorkerKafkaConfig`:
```
listener throws ─► DefaultErrorHandler: wait 1 s, redeliver the SAME record (max 3 attempts in total)
                └► still failing ─► DeadLetterPublishingRecoverer copies it to vros.optimization.requests.DLT
                                    (+ headers: exception class/message, original topic/partition/offset)
                                    offset committed → the partition is NOT blocked by a "poison" message
DLT ─► DeadLetterListener: logs it and publishes status FAILED to .solutions → VROS marks the job FAILED
```
`InvalidProblemException` (e.g. no vehicles) skips the retries: a wrong request stays wrong.

**Publishing after commit.** VROS publishes the request in an `AFTER_COMMIT` transactional event
listener, so the worker never receives a job that VROS rolled back. The remaining gap (commit
succeeded, VROS crashed before publishing → job stays PENDING) is the *dual-write problem*, solved
with a transactional outbox such as the Spring Modulith event publication registry
(Lab 8 Advanced – not implemented yet, see IMPLEMENTATION_REPORT.md, section 8).

## 6. REST API (VROS)

| Method | URL | Result |
|---|---|---|
| CRUD | `/api/scenarios` | name + vehicle ids + delivery ids (validated, 404 for unknown ids) |
| POST | `/api/optimization/jobs` `{scenarioId, simulateFailure}` | **202 Accepted**, `Location: /api/optimization/jobs/{id}`, job in `PENDING` |
| GET | `/api/optimization/jobs/{id}` | `PENDING` → `ACKNOWLEDGED` → `COMPLETED` / `FAILED` |
| GET | `/api/optimization/jobs/{id}/solution` | routes; **409 Conflict** while not `COMPLETED` |

## 7. Try it

```bash
cd VehicleRegulationProject && docker compose up -d     # Kafka on 9092, Kafka UI on http://localhost:8085
./mvnw spring-boot:run                                  # terminal 1: VROS
cd ../OptimizationWorker && ./mvnw spring-boot:run      # terminal 2: the worker
```
Then create a scenario and submit it (`POST /api/scenarios`, then `POST /api/optimization/jobs`). In Kafka UI open *Topics* to see
the messages, and *Consumers* to see the groups `vros-api` and `optimization-workers` with their lag.

Tests: `OptimizationWorker/./mvnw test` runs `NearestNeighbourSolverTest` and
`RetryAndDeadLetterTests` (embedded Kafka: a valid job → ack + COMPLETED; a failing job → exactly
3 attempts → DLT → FAILED).
