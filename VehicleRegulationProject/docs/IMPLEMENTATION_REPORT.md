# Implementation report – Labs 5 to 8

Project: **Vehicle Routing Optimization System (VROS)** – Enterprise Architectures 2026-2027.
Scope of this round of work (branch `labs-5-8`, starting from commit `86d3f0f`):

| Lab | Part | Status |
|---|---|---|
| 4 – JPA | all | already graded, unchanged |
| 5 – REST | Advanced | **done** (Flyway, HATEOAS, versioning + migration strategy) |
| 6 – Security | Advanced | **done** (access + refresh tokens, Keycloak/OIDC) – plus fixes to Homework items |
| 7 – Messaging | Compulsory + Homework | **done** (Kafka, OptimizationWorker, solver, endpoints, retry + DLT) |
| 7 – Messaging | Advanced | **done** (`@Async` thread pool with back-pressure, partitions + consumer groups + Kafka metrics + load test, WebSocket/STOMP live progress) – code delivered, see section 6.1 for its verification status |
| 8 – Modulith | Compulsory + Homework | **done** (modules, internal packages, allowed dependencies, domain event, module tests) |
| 8 – Modulith | Advanced | not done (event publication registry, named interfaces, generated diagrams) |

Related documents: [ARCHITECTURE.md](ARCHITECTURE.md) (structure before/after),
[API_VERSIONING.md](API_VERSIONING.md), [SECURITY.md](SECURITY.md), [MESSAGING.md](MESSAGING.md).

---

## 1. Technologies used

| Technology | Version | Used for | Why it is relevant |
|---|---|---|---|
| Java | 17 | language of both applications | LTS version targeted by Spring Boot 3 (note: Lombok needs JDK 17 for the build, not 27) |
| Spring Boot | 3.4.2 | application framework, auto-configuration | standard for enterprise Java services |
| Spring Data JPA / Hibernate | Boot-managed | persistence, Criteria API search | object-relational mapping, repositories |
| PostgreSQL | 18 | relational database | production-grade RDBMS |
| Flyway | Boot-managed | versioned schema migrations V1–V5 | schema changes are code: reviewed, repeatable, ordered |
| Spring Web MVC | Boot-managed | REST controllers | HTTP API |
| Spring HATEOAS | Boot-managed | HAL links (`_links`, `_embedded`) | clients discover related resources instead of hard-coding URLs |
| Jackson (+ XML dataformat) | Boot-managed | JSON / XML content negotiation | one resource, several representations |
| Bean Validation | Boot-managed | request validation (`@Valid`, `@NotBlank`, ...) | invalid input rejected with 400 before business code |
| springdoc-openapi | 2.8.5 | Swagger UI, API groups v1/v2, OAuth2 login button | living API documentation |
| Spring Security | Boot-managed | URL + method security (`@PreAuthorize`) | authentication and role-based authorisation |
| OAuth2 Resource Server (Nimbus JOSE) | Boot-managed | verifying JWTs from two issuers | standard bearer-token validation |
| jjwt | 0.11.5 | issuing VROS's own access tokens | signing HS256 JWTs |
| BCrypt | Spring Security | password hashing | slow, salted hashes for passwords |
| Keycloak | 26.0 (Docker) | identity provider, OpenID Connect | central login, SSO, roles managed outside the app |
| Apache Kafka | 3.8.1 (Docker, KRaft) | message broker | asynchronous, decoupled communication between applications |
| Spring for Apache Kafka | 3.3.2 | `KafkaTemplate`, `@KafkaListener`, error handling, DLT | idiomatic Kafka integration |
| Kafka UI (provectus) | latest (Docker) | inspecting topics, messages, consumer groups | observability during development and demos |
| Spring Modulith | 1.3.0 | module model, `verify()`, `@ApplicationModuleListener`, `@ApplicationModuleTest` | makes and keeps the monolith modular |
| Docker Compose | – | running Keycloak, Kafka, Kafka UI | reproducible local infrastructure |
| JUnit 5, AssertJ, MockMvc, Mockito | Boot-managed | tests | automated verification |
| spring-kafka-test (`@EmbeddedKafka`) | 3.3.2 | real Kafka broker inside a test | testing retry/DLT without Docker |
| Lombok | Boot-managed | getters/setters on entities | less boilerplate |

---

## 2. Preparation (fixes needed before the labs could be tested)

| Problem found | Fix | Files |
|---|---|---|
| Fresh database had no ADMIN (seed SQL was in `db/schema.sql`, which never ran; registration only creates customers) | `AdminSeeder` (every profile, idempotent, hashes with the same `PasswordEncoder` as login); prod password only from env var `VROS_ADMIN_PASSWORD` | `identity/internal/AdminSeeder.java`, `application*.properties` |
| No demo data | `DevDataSeeder` (dev only): one depot in Iași, a driver, a van | `fleet/internal/DevDataSeeder.java` |
| Dev profile did not really bypass security: `permitAll()` disabled URL security but `@PreAuthorize` still returned 403 and controllers got a null `Authentication` | `DevAuthenticationFilter`: a request without token runs as a fake ADMIN; a real token still wins | `identity/internal/DevAuthenticationFilter.java`, `SecurityConfig.java` |
| Public `/api/auth/debug-auth` returned 500 without a token | removed | `AuthController.java` |
| Outdated `db/schema.sql`, broken `schema-locations` property, leftover note | removed – Flyway migrations are the only schema source | resources |

---

## 3. Lab 8 – Domain-Driven Design and Spring Modulith (Compulsory + Homework)

**Concepts.** *Bounded context*: split the application by business capability, not by technical
layer. *Aggregate*: a cluster saved and kept consistent as a unit; other aggregates are
referenced by id. *Domain event*: a business fact in the past tense, published by the owner of the
data. *Modular monolith*: one deployable with boundaries enforced like between services.

| Requirement | Implementation |
|---|---|
| Spring Modulith dependencies | BOM 1.3.0, `spring-modulith-starter-core`, `spring-modulith-events-api`, `spring-modulith-starter-test` |
| Top-level packages per capability | `identity`, `customer`, `fleet`, `delivery`, `scenario`, `optimization`, `shared` – all classes moved with `git mv` (history kept) |
| `internal` package per module | every module: public API in the root package, implementation in `internal/` |
| Explicit public APIs for synchronous communication | `CustomerService.exists(...)`, `UserAccounts.register(...)`, `VehicleService`, `DeliveryService`, `ScenarioService`, ... |
| `@ApplicationModule(allowedDependencies = ...)` | in each module's `package-info.java` (e.g. `delivery` → `customer`, `shared`) |
| Domain event | `CustomerDeletedEvent` published by `CustomerServiceImpl.deleteCustomer`, handled in `delivery` by `CustomerDeletedListener` (`@ApplicationModuleListener` + `@EnableAsync`) |
| JUnit test verifying the project | `ModularityTests`: `ApplicationModules.of(...).verify()` + module printout |
| `@ApplicationModuleTest` | `DeliveryModuleTests` (standalone delivery module, `CustomerService` mocked, `Scenario` API waits for the async listener); `CustomerApiVersioningTests` (`DIRECT_DEPENDENCIES` mode) |

Refactorings that removed the dependency cycles and the database change (`V3`) are described in
[ARCHITECTURE.md](ARCHITECTURE.md#3-design-decisions-domain-driven-design).

**Why it matters.** Boundaries that are only conventions erode; `verify()` fails the build as soon
as a class reaches into another module's internals or creates a cycle. Modules can be understood,
tested (`@ApplicationModuleTest`) and later extracted independently.

**Verified.** `ModularityTests` 2/2 (8 modules listed, no violations); `DeliveryModuleTests` 1/1 –
the log shows the listener on a background thread: `Customer … was deleted -> removed 2 deliveries`.

---

## 4. Lab 5 – RESTful services (Advanced)

### 4.1 Flyway schema migrations
Already introduced before this round (`V1`, `V2`); extended with `V3`–`V5`. The old
`db/schema.sql` was deleted so there is a single source of truth. Hibernate runs with
`ddl-auto=validate`.

### 4.2 HATEOAS on the customer endpoints
- `CustomerModelAssemblerV1` / `V2` add the same links on every customer endpoint (list, by id,
  `/me`, update): `self`, `deliveries` (related resource), `customers` (collection), and on v1
  `successor-version` (the v2 URL).
- Lists return `CollectionModel` + `@Relation(collectionRelation = "customers")` → proper HAL:
  `_embedded.customers[]` and `_links.self` (before: plain lists rendered `"links":[]`).
- The `deliveries` link is built from the URL, so `customer` does not depend on `delivery`.

### 4.3 API versioning and migration strategy
- **URI versioning**: `/api/v1/customers` (deprecated) and `/api/v2/customers` (current; `fullName`
  instead of `name`, flat `latitude`/`longitude`). v2 got full parity with v1 (list, `/me`, by id,
  PUT, DELETE, deliveries).
- One `CustomerService` for both versions; versions differ only in representation
  (assemblers, `UpdateCustomerRequestV2.toUpdateRequest()`).
- `ApiV1DeprecationInterceptor` adds standard headers to every `/api/v1/**` response:
  `Deprecation: @1796083200` (RFC 9745), `Sunset: Wed, 30 Jun 2027 23:59:59 GMT` (RFC 8594),
  `Link: <…/api/v2/…>; rel="successor-version"`, and logs each v1 call (usage monitoring).
- Swagger UI: separate groups, v1 operations shown as deprecated.
- Migration strategy, lifecycle and client guide: [API_VERSIONING.md](API_VERSIONING.md).

Additional fixes: `CustomerAccessGuard` (admin-or-owner check shared by v1 and v2 – v2 had none),
ETag filter now covers `/api/*` (it missed `/api/v1/customers`), Bean Validation error handler
(400 with field list), 404 instead of 500 for missing vehicles/depots/deliveries.

**Verified.** `CustomerApiVersioningTests` (MockMvc): v1 headers + HAL links, v2 field names and no
deprecation headers, XML representation, HAL collection.

---

## 5. Lab 6 – Security (Advanced)

### 5.1 Access + refresh tokens
| | Access token | Refresh token |
|---|---|---|
| Format | JWT (HS256): `iss=vros-api`, `sub=email`, `roles`, `iat`, `exp` | 256 random bits, Base64url (opaque) |
| Lifetime | 15 min (was 48 h) | 7 days |
| Storage | nowhere (self-contained) | SHA-256 hash in `refresh_tokens.token_hash` |
| Revocable | no | yes (logout deletes it) |

- **Rotation**: `POST /api/auth/refresh` returns a new pair and invalidates the presented refresh
  token – each refresh token works once; a stolen one is detected on the next use.
- `InvalidRefreshTokenException` → 401 (`IdentityExceptionHandler`); logout is safe for anonymous
  callers.

### 5.2 Keycloak / OpenID Connect
- **Goal**: Keycloak is the identity provider – users, passwords, roles, 2FA, SSO live there; VROS
  never sees those passwords and only verifies signed tokens.
- Realm as code: `keycloak/vros-realm.json` (realm `vros`, roles `ADMIN`/`DRIVER`/`CUSTOMER`,
  clients `vros-swagger` – Authorization Code + PKCE – and `vros-cli` – password grant for curl,
  users `admin`/`driver`/`customer`), imported by Docker Compose on port 8180.
- `TrustedIssuers` (Spring `JwtIssuerAuthenticationManagerResolver`) trusts exactly two issuers:
  VROS (HS256 secret) and Keycloak (RS256, public keys from the JWK Set URL, fetched lazily).
- `KeycloakJwtAuthenticationConverter` maps `realm_access.roles` → `ROLE_*` and uses the `email`
  claim as user name (matches the VROS database).
- Swagger UI "Authorize → Keycloak" runs the Authorization Code + PKCE flow in the browser.
- The custom `JwtAuthenticationFilter` was **deleted**: in prod it ran before the resource server,
  which then rejected VROS's own tokens, while Keycloak tokens crashed the filter.

**Verified.** `TokenLifecycleTests` 4/4 (15-min JWT with correct claims, rotation, logout
revocation, forged token → 401 even in dev). Manually: refresh 200 then 401 on reuse; Keycloak
driver token → `POST /api/depots` **403**, admin token → **201** (role mapping works).
Details: [SECURITY.md](SECURITY.md).

---

## 6. Lab 7 – Messaging (Compulsory + Homework)

**Why.** Solving a routing problem can take long; a REST call must not wait for it. VROS stores a
job, publishes a message and answers `202 Accepted`; a separate application solves it. This gives
temporal decoupling (the worker can be offline), load levelling and independent scaling.

| Requirement | Implementation |
|---|---|
| Message broker | Kafka 3.8.1, KRaft mode, Docker Compose; Kafka UI on 8085 |
| Separate project `OptimizationWorker` | sibling Maven project, Spring Boot without web server, own copies of the message records |
| VROS publishes requests | `OptimizationRequestPublisher` → `vros.optimization.requests` (3 partitions, key = job id), **after commit** (`@TransactionalEventListener`); the message is a self-contained snapshot (depot, vehicles, deliveries with coordinates) built by `ProblemBuilder` |
| Worker consumes and acknowledges | `OptimizationRequestListener` (group `optimization-workers`) → `vros.optimization.acks` |
| Greedy nearest-neighbour VRP solver | `NearestNeighbourSolver`: largest vehicle first; repeatedly the nearest unserved delivery that still fits; back to the depot; leftovers reported as unassigned. Haversine distances (`GeoDistance`) |
| Worker publishes solutions, VROS consumes | `ResultPublisher` (waits for the broker: `send().get()`) → `vros.optimization.solutions` → `OptimizationResultListener` (group `vros-api`) → `OptimizationJobUpdater` (idempotent: duplicates and out-of-order messages ignored) |
| REST endpoints | `POST /api/optimization/jobs` → 202 + `Location`; `GET /api/optimization/jobs/{id}` → `PENDING`/`ACKNOWLEDGED`/`COMPLETED`/`FAILED`; `GET /api/optimization/jobs/{id}/solution` → routes (409 while not completed). Plus scenario CRUD `/api/scenarios` (input of a job) |
| DLQ handler + retry | `DefaultErrorHandler` with `FixedBackOff` (3 attempts, 1 s) → `DeadLetterPublishingRecoverer` → `vros.optimization.requests.DLT`; `InvalidProblemException` not retried; `DeadLetterListener` logs and reports `FAILED` to VROS |

Database: `V5__optimization_jobs`. Message formats and reliability discussion:
[MESSAGING.md](MESSAGING.md).

**Verified.**
- Worker: `NearestNeighbourSolverTest` 3/3, `RetryAndDeadLetterTests` 2/2 on an embedded Kafka –
  log: `attempt 1 … attempt 2 … attempt 3 failed → DEAD LETTER → FAILED`.
- End to end (Docker Kafka, 5 deliveries in Iași, vans of 1500 and 800):
  job acknowledged after 0.21 s, completed 0.04 s later – 2 routes, 18.435 km, loads 1400 / 600,
  nothing unassigned. The 1400 (not 1500) load is the expected weakness of the greedy heuristic:
  it picked the nearer Pacurari (300) over Nicolina (400) and never reconsiders.
- Simulated failure: job `FAILED` about 2.5 s later (3 attempts with 1 s backoff, then DLT).

### 6.1 Lab 7 – Advanced

| Requirement | Implementation |
|---|---|
| Async solving, worker keeps accepting messages, thread-pool limit | `@EnableAsync`; `AsyncConfig` → `ThreadPoolTaskExecutor` "optimizationExecutor" (`worker.async.pool-size=2`); `OptimizationTask.solve()` is `@Async` and returns a `CompletableFuture`; the listener only acks, validates and hands over. `SolverSlots` (semaphore, `pool-size + max-waiting`) makes the listener wait when the worker is full, so records stay in Kafka instead of being rejected. Solver-thread failures are copied to the DLT by hand → `FAILED` as before |
| Kafka scalability features + throughput metrics | 3 partitions, key = job id (even spread), consumer group `optimization-workers` shared by all worker instances (rebalancing on start/stop); broadcast group `vros-live-<uuid>` per VROS instance for progress; `WorkerStats` logs every 30 s partitions, jobs/min, avg solve time, peak parallelism and Kafka client metrics (`records-consumed-rate`, `records-lag-max`, `fetch-latency-avg`, `record-send-rate`); `scripts/load_test.py` measures end-to-end throughput and jobs per worker |
| WebSocket + STOMP progress broadcast | Worker → `vros.optimization.progress` (STARTED, SOLVING n%); VROS `OptimizationProgressListener` + `JobUpdatesBroadcaster` → STOMP `/topic/optimization/jobs` and `/topic/optimization/jobs/{id}` (PENDING, ACKNOWLEDGED, RUNNING, COMPLETED, FAILED); `WebSocketConfig` endpoint `/ws`; client page `/live/optimization.html` |

Test: `AsyncProcessingTests` (embedded Kafka; pool 2, 4 jobs of ~1.5 s): job 2 acknowledged before
job 1's solution, peak parallelism exactly 2, all 4 completed, progress published.
Verification on the real setup: to be filled in after running the demo (1 vs 2 workers, live page).
Details: [MESSAGING.md](MESSAGING.md), section 8.

---

## 7. Tests overview

| Project | Test | What it proves |
|---|---|---|
| VROS | `ModularityTests` | module boundaries, no cycles, allowed dependencies |
| VROS | `DeliveryModuleTests` | module in isolation + domain event handled asynchronously |
| VROS | `CustomerApiVersioningTests` | HATEOAS, versioning headers, JSON/XML |
| VROS | `TokenLifecycleTests` | access/refresh token lifecycle, rotation, revocation, forged tokens |
| VROS | `VehicleRegulationProjectApplicationTests` | full context starts (needs PostgreSQL + Kafka) |
| Worker | `NearestNeighbourSolverTest` | solver correctness, capacity, distances |
| Worker | `RetryAndDeadLetterTests` | ack + solution; 3 attempts → DLT → FAILED |
| Worker | `AsyncProcessingTests` | background solving, pool limit respected, listener not blocked, progress events |

Run: `./mvnw clean test` in each project (VROS tests need the local PostgreSQL; worker tests need
nothing).

---

## 8. Not done (future work)

- **Lab 7 Advanced – possible improvements**: commit the Kafka offset only after the solution is
  sent (async acks), so a crash mid-solve re-delivers the job; STOMP broker relay and
  authenticated WebSocket subscriptions for several VROS instances in production.
- **Lab 8 Advanced**: persistent event publication registry (transactional outbox – would also make
  publishing optimization requests reliable), `@NamedInterface` + a test detecting a boundary
  violation, generated module documentation/diagrams (`Documenter`).
- Small: the worker's `failureReason` still contains Spring's wrapper text before the real cause.
