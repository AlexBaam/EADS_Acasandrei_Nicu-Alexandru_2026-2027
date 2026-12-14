# Architecture

VROS is a **modular monolith**: one Spring Boot application, one deployment, one database –
but split into business modules with explicit, verified boundaries (Spring Modulith, Lab 8).
Lab 7 (Kafka + a separate OptimizationWorker application) was removed from the project.

```
                          ┌──────────── VehicleRegulationProject (port 8080) ────────────┐
  Client ──HTTP/JSON──►   │  identity  customer  fleet  delivery  scenario  shared       │
  (curl, Swagger UI)      └───────────┬──────────────────────────────────────────────────┘
        │                             │ JDBC (Flyway, JPA)
        │ OIDC login                  ▼
        ▼                     PostgreSQL vros_db
   Keycloak (8180)
   realm "vros"
```

Infrastructure (`VehicleRegulationProject/docker-compose.yml`): Keycloak 26 (8180).
PostgreSQL runs locally on 5432.

---

## 1. How the structure changed

### Before (commit `86d3f0f`, "Lab 6 Advanced")

Packages were organised by **technical layer**:

```
com.example.vehicleregulationproject
├── common/        Coordinates, Role
├── config/        SecurityConfig, OpenApiConfig, WebConfig
├── exception/     exceptions + GlobalExceptionHandler
├── security/      JWT filter, JwtService, user details, Keycloak converter
└── domain/        ← ALL business code in one place
    ├── auth/  token/  depot/  vehicle/  delivery/  scenario/  home/
    └── user/  common/  customer/  driver/
```

Problems:
- Spring Modulith would have seen `domain` as **one giant module**.
- **Dependency cycles**: `CustomerEntity` ⇄ `DeliveryEntity` (each referenced the other),
  `CustomerServiceImpl` used `DeliveryRepository`, `AuthService` used `CustomerRepository`
  while customers depended on users, `ScenarioEntity` referenced the internal entities of
  vehicles and deliveries.
- Database: `deliveries.customer_id` had `ON DELETE CASCADE`, so deleting a customer silently
  deleted delivery data owned by another part of the code.
- Infrastructure leftovers: an unused `db/schema.sql` beside the Flyway migrations, a
  `debug-auth` endpoint, a custom JWT filter that conflicted with the OAuth2 resource server.

### After

Packages are organised by **business capability** (bounded contexts). Each module exposes a
small public API in its root package and hides everything else in `internal/`:

```
com.example.vehicleregulationproject
├── VehicleRegulationProjectApplication, HomeController
├── identity/        users, roles, login, JWT access + refresh tokens, Keycloak, Spring Security
│   ├── UserEntity, Role, UserAccounts                       ← public API
│   └── internal/    AuthController, AuthService, JwtService, RefreshTokenService, TrustedIssuers,
│                    SecurityConfig, DevAuthenticationFilter, AdminSeeder, ...
├── customer/        customer profiles, registration, versioned REST API (v1 deprecated, v2 current)
│   ├── CustomerService, DTOs v1/v2, CustomerDeletedEvent    ← public API
│   └── internal/    entity, repository, controllers v1/v2, HATEOAS assemblers, access guard,
│                    deprecation interceptor
├── fleet/           depots, vehicles, drivers (they always change together → one module)
│   ├── DepotService, VehicleService, DriverService, DTOs
│   └── internal/    entities, repositories, controllers, DevDataSeeder
├── delivery/        delivery requests, Criteria search, reaction to deleted customers
│   ├── DeliveryService, DTOs
│   └── internal/    entity, repositories, controllers, CustomerDeletedListener
├── scenario/        named set of vehicles + deliveries to be planned together
│   ├── ScenarioService, ScenarioDto, ScenarioRequest
│   └── internal/    entity (id collections), repository, controller
└── shared/          shared kernel: Coordinates, ErrorResponse, MessageResponse,
                     common exceptions, GlobalExceptionHandler, config/ (OpenAPI, ETag filter)
```

---

## 2. Module dependency graph

Verified on every build by `ModularityTests` (`ApplicationModules.verify()`): no cycles,
no access to another module's `internal` package, only declared dependencies.

```mermaid
graph LR
    scenario --> fleet
    scenario --> delivery
    delivery --> customer
    customer --> identity
    fleet --> identity
    scenario --> shared
    delivery --> shared
    customer --> shared
    fleet --> shared
    identity --> shared
```

| Module | May depend on (`@ApplicationModule(allowedDependencies = ...)`) | Publishes |
|---|---|---|
| `shared` | – | – |
| `identity` | `shared` | – |
| `customer` | `identity`, `shared` | `CustomerDeletedEvent` |
| `fleet` | `identity`, `shared` | – |
| `delivery` | `customer`, `shared` | – |
| `scenario` | `fleet`, `delivery`, `shared` | – |

---

## 3. Design decisions (Domain-Driven Design)

**Reference other aggregates by id.** An aggregate (a delivery, a customer, a scenario) is saved
and kept consistent as a unit. Aggregates of *different* modules no longer hold Java references
to each other:

| Before | After |
|---|---|
| `DeliveryEntity.customer` (`@ManyToOne CustomerEntity`) | `DeliveryEntity.customerId` (`UUID`) |
| `CustomerEntity.deliveries` (`@OneToMany`) | removed |
| `ScenarioEntity.vehicles/deliveries` (`@ManyToMany` internal entities) | `@ElementCollection Set<UUID>` – same join tables |

Inside one module object references remain (depot ↔ vehicle ↔ driver in `fleet`).

**Synchronous calls go through public APIs only.** Example: before creating a delivery,
`DeliveryServiceImpl` calls `CustomerService.exists(id)` – never `CustomerRepository`.

**Asynchronous reactions go through domain events.** `customer` publishes
`CustomerDeletedEvent` when a customer is deleted; `delivery` handles it with
`@ApplicationModuleListener` (after commit, in the background, in a new transaction) and removes
that customer's deliveries. The customer module does not know the delivery module exists.

**Moving code to the module that owns the data.** `GET /api/v1/customers/{id}/deliveries` keeps
its URL but lives in `delivery` (it returns delivery data). Customer registration keeps
`POST /api/auth/register/customer` but lives in `customer`, which creates the login through
`identity.UserAccounts`. Both moves removed cycles.

**No foreign keys across modules.** Migration `V3` dropped `fk_delivery_customer`; the rule is
now enforced by the modules (existence check + event). This also means the delivery module
could later move to its own database or service.

**Shared kernel kept small.** `shared` contains only stable, logic-free types every module needs.

---

## 4. Database (Flyway migrations)

| Version | Purpose |
|---|---|
| `V1__init_schema` | users, depots, drivers, customers, vehicles, deliveries, scenarios + join tables |
| `V2__add_refresh_tokens` | refresh token table |
| `V3__decouple_deliveries_from_customers` | drop cross-module FK, add index on `customer_id` (Lab 8) |
| `V4__hash_refresh_tokens` | store SHA-256 hashes only: delete plain tokens, rename `token` → `token_hash` (Lab 6) |
| `V5__optimization_jobs` | optimization job table (Lab 7, removed later) |
| `V6__drop_optimization_jobs` | drops that table after Lab 7 was removed; V5 stays because Flyway already applied it |

`spring.jpa.hibernate.ddl-auto=validate`: Hibernate only checks that the entities match the
schema; Flyway is the only thing that changes it.

---

## 5. Remaining coupling and possible improvements

- `customer` and `fleet` reference `identity.UserEntity` directly (customers and drivers *are*
  users, Lab 6). A purist alternative: keep only a `userId` and ask `identity` for name/email.
- `scenario_deliveries` / `scenario_vehicles` still have FKs to tables of other modules.
- A `@NamedInterface` per module (Lab 8 Advanced, not done) would narrow what each module can see.
