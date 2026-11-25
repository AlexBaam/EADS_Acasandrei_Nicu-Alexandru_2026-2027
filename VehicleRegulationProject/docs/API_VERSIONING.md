# API versioning and migration strategy

This document describes how the VROS REST API is versioned, what changed between
versions, and how clients move from one version to the next.
It currently applies to the **customer** resource, the only resource with two versions.

## 1. Versioning scheme: URI-based

The major version is part of the path:

```
/api/v1/customers/...    deprecated
/api/v2/customers/...    current
```

**Why URI versioning?**

| Option | Pros | Cons |
|---|---|---|
| **URI** (`/api/v2/...`) – *chosen* | Visible in logs, links and browser; trivial to route, cache and document (separate Swagger groups); easy to test with curl | The URL of a resource changes between versions |
| Header (`X-API-Version: 2`) | URL stays stable | Invisible in links/logs, easy to forget, caches need `Vary` |
| Media type (`Accept: application/vnd.vros.v2+json`) | Most "RESTful" | Hardest for clients and tooling |

Only **breaking** changes create a new major version. Adding an optional field or a new
endpoint is *not* breaking and is done inside the current version.

## 2. What changed from v1 to v2

| v1 field | v2 field | Change |
|---|---|---|
| `name` | `fullName` | renamed |
| `coordinates.latitude` | `latitude` | flattened |
| `coordinates.longitude` | `longitude` | flattened |
| `id`, `email`, `phone`, `address` | same | – |
| `_links` (`self`, `deliveries`, `customers`, `successor-version`) | `_links` (`self`, `deliveries`, `customers`) | v2 links point to v2 URLs |

Request bodies follow the same mapping: `PUT /api/v1/customers/{id}` takes
`{name, phone, address, coordinates:{latitude, longitude}}`,
`PUT /api/v2/customers/{id}` takes `{fullName, phone, address, latitude, longitude}`.

Endpoint parity – everything v1 offers exists in v2:

| Operation | v1 | v2 |
|---|---|---|
| List (ADMIN) | `GET /api/v1/customers` | `GET /api/v2/customers` |
| Own profile | `GET /api/v1/customers/me` | `GET /api/v2/customers/me` |
| One customer | `GET /api/v1/customers/{id}` | `GET /api/v2/customers/{id}` |
| Update | `PUT /api/v1/customers/{id}` | `PUT /api/v2/customers/{id}` |
| Delete | `DELETE /api/v1/customers/{id}` | `DELETE /api/v2/customers/{id}` |
| Customer's deliveries | `GET /api/v1/customers/{id}/deliveries` | `GET /api/v2/customers/{id}/deliveries` |
| Register | `POST /api/auth/register/customer` (unversioned) | same |

## 3. How it is implemented

- **One service, several representations.** `CustomerService` (customer module public API)
  knows nothing about versions. Each version has its own controller
  (`CustomerControllerV1`, `CustomerControllerV2`) and its own HATEOAS assembler
  (`CustomerModelAssemblerV1`, `CustomerModelAssemblerV2`) that turn the same data into the
  v1 or v2 shape. Business rules and security (`CustomerAccessGuard`) are shared, so the
  versions cannot drift apart.
- **v2 input is translated**, never duplicated: `UpdateCustomerRequestV2.toUpdateRequest()`.
- **Swagger UI** has separate groups "1. v1-legacy" and "2. v2-current"; v1 operations are
  shown as deprecated (`@Deprecated` on the controller).

## 4. Lifecycle of v1

| Date | Phase | What happens |
|---|---|---|
| until 30 Nov 2026 | Active | v1 is the current version |
| **1 Dec 2026** | **Deprecated** | v2 released. v1 still works unchanged, but every v1 response announces its end (headers below). No new features in v1 |
| 1 Dec 2026 – 30 Jun 2027 | Migration window | Clients move to v2. v1 usage is monitored |
| **30 Jun 2027 23:59:59 UTC** | **Sunset** | v1 is switched off |
| after sunset | Retired | v1 URLs answer `410 Gone` with a pointer to v2 (one release), then the v1 code is deleted |

The dates are configured in `application.properties`
(`vros.api.v1.deprecated-at`, `vros.api.v1.sunset-at`).

### Machine-readable deprecation signals

Every response under `/api/v1/**` (added by `ApiV1DeprecationInterceptor`):

```http
Deprecation: @1796083200
Sunset: Wed, 30 Jun 2027 23:59:59 GMT
Link: </api/v2/customers/71ff2d10-...>; rel="successor-version"
```

- `Deprecation` – RFC 9745; the value is the moment of deprecation as Unix seconds (`@` prefix).
- `Sunset` – RFC 8594; the date after which v1 stops responding.
- `Link rel="successor-version"` – the same resource in v2, so a client can find the replacement automatically.
- v1 HAL bodies also contain a `successor-version` link.
- v2 responses carry **no** `Deprecation` header (absence = not deprecated).

### Monitoring

Each v1 call is logged (`Deprecated API v1 call: GET /api/v1/... (user-agent: ...)`).
Before the sunset date, these logs show which clients still need to migrate; they are
contacted directly. If v1 traffic is not zero close to the sunset, the sunset can be moved
later once (and the `Sunset` header updated) – never earlier.

## 5. Migration guide for clients

1. Replace `/api/v1/customers` with `/api/v2/customers` in all URLs
   (or follow the `successor-version` link from any v1 response).
2. Read `fullName` instead of `name`.
3. Read `latitude` / `longitude` directly instead of `coordinates.latitude` / `coordinates.longitude`.
4. Send updates in the v2 shape: `{fullName, phone, address, latitude, longitude}`.
5. Prefer following `_links` (`self`, `deliveries`, `customers`) over building URLs by hand –
   then the next version change only affects the entry point.
6. Make sure your client logs or alerts on a `Deprecation` / `Sunset` header – that is how you
   will be warned about v3.

## 6. Rules for future versions

- A new major version is introduced only for breaking changes, and the previous version stays
  available for at least **6 months** after the new one is released.
- At most **two** versions are live at the same time.
- The new version must offer every operation of the old one before the old one is deprecated.
- Deprecation and sunset are always announced with the headers above and in this document.
