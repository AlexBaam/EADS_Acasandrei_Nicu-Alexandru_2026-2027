# VROS – Vehicle Routing Optimization System

Backend for managing depots, vehicles, drivers, customers and deliveries, and grouping them into
scenarios (sets of vehicles and deliveries to be planned together).

Enterprise Architectures labs 4–6 and 8, 2026-2027 (Lab 7 – Kafka messaging – was removed) – Acasandrei Nicu-Alexandru.

## Documentation

| Document | Contents |
|---|---|
| [docs/IMPLEMENTATION_REPORT.md](docs/IMPLEMENTATION_REPORT.md) | what was implemented per lab, technologies and why, verification results |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | modules, structure before/after, DDD decisions, migrations, remaining coupling |
| [docs/API_VERSIONING.md](docs/API_VERSIONING.md) | v1 → v2 customer API, deprecation headers, migration strategy |
| [docs/SECURITY.md](docs/SECURITY.md) | access/refresh tokens, Keycloak, OIDC flows |

## Requirements

- **JDK 17** for building (Lombok does not support newer compilers yet). Tip: put
  `JAVA_HOME=/path/to/jdk-17` in `~/.mavenrc` so `./mvnw` always uses it.
- PostgreSQL on `localhost:5432`, database `vros_db` (credentials in `application-dev.properties`)
- Docker (Keycloak)

## Running

```bash
# 1. infrastructure: Keycloak :8180
cd VehicleRegulationProject
docker compose up -d

# 2. VROS (profile dev by default): http://localhost:8080, Swagger UI: /swagger-ui.html
./mvnw spring-boot:run
```

Flyway creates/updates the schema on startup (V1–V6; V6 drops the table of the removed Lab 7). An admin account is created if missing:
`admin@vros.local` / `admin123` (dev).

**Profiles.** `dev` (default): requests without a token run as admin, tokens that are sent are
still verified. `prod`: everything except `/`, `/api/auth/**` and the API docs needs a valid
token; set `VROS_ADMIN_PASSWORD`, `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Main endpoints

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/login`, `/refresh`, `/logout`, `/register/customer` |
| Customers | `/api/v2/customers` (current), `/api/v1/customers` (deprecated), `…/{id}/deliveries` |
| Fleet | `/api/depots`, `/api/vehicles`, `/api/drivers` |
| Deliveries | `/api/deliveries` |
| Scenarios | `/api/scenarios` |

## Tests

```bash
./mvnw clean test                       # all tests (needs PostgreSQL)
./mvnw test -Dtest=ModularityTests      # module structure only, no database needed
```
