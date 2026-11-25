# Security: tokens and Keycloak

VROS is a stateless REST API. Every protected request carries an **access token** in the
`Authorization: Bearer <token>` header. VROS accepts tokens from **two issuers**:

| Issuer (`iss` claim) | Who logs the user in | Signature | Where roles come from |
|---|---|---|---|
| `vros-api` | VROS itself: `POST /api/auth/login` (e-mail + BCrypt password from the `users` table) | HS256, shared secret | `roles` claim, copied from `users.role` |
| `http://localhost:8180/realms/vros` | **Keycloak** (OpenID Connect) | RS256, Keycloak's private key; VROS verifies with Keycloak's public keys | `realm_access.roles` |

Both kinds of token become the same thing inside VROS: an authenticated user whose **name is
the e-mail** and whose authorities are `ROLE_ADMIN` / `ROLE_DRIVER` / `ROLE_CUSTOMER`.
Everything after that (`@PreAuthorize`, ownership checks, `/me` endpoints) does not know
which issuer was used.

Code: `identity/internal` – `TrustedIssuers`, `SecurityConfig`, `JwtService`,
`RefreshTokenService`, `KeycloakJwtAuthenticationConverter`.

---

## 1. Own login: access token + refresh token

```
POST /api/auth/login   {email, password}
  → { accessToken, refreshToken, type: "Bearer", expiresIn: 900 }
```

| | Access token | Refresh token |
|---|---|---|
| Format | JWT (signed, readable by anyone, e.g. on jwt.io) | Opaque: 256 random bits, Base64url |
| Lifetime | **15 min** (`vros.security.jwt.access-token-ttl=PT15M`) | **7 days** (`...refresh-token-ttl=P7D`) |
| Sent | On **every** API request | **Only** to `POST /api/auth/refresh` |
| Checked by | Signature + expiry, **no database** | Database lookup (`refresh_tokens`) |
| Revocable | No (valid until it expires) | Yes (logout deletes it) |
| Stored by VROS | Nowhere | SHA-256 **hash** only (`token_hash`) |

**Why two tokens?** A JWT is fast (no DB per request) but cannot be revoked. Keeping it short
limits the damage if it is stolen. The refresh token gives a long session without long-lived
JWTs, and because it lives in the database it can be revoked.

**Rotation.** `POST /api/auth/refresh {refreshToken}` returns a new access token **and a new
refresh token**; the presented one is invalidated. Each refresh token works once. If a stolen
refresh token is used, the legitimate client's next refresh fails (401) and the user logs in
again, which also ends the attacker's session.

**Logout.** `POST /api/auth/logout` deletes the refresh token. The current access token keeps
working until it expires (max 15 min) – the client must discard it.

**Hashing.** Refresh tokens are stored like passwords: only a SHA-256 hash. A leaked database
does not contain usable tokens. (SHA-256 without salt is enough because the token is random;
passwords need BCrypt because humans choose guessable ones.)

Example access-token payload:
```json
{ "iss": "vros-api", "sub": "admin@vros.local", "roles": ["ADMIN"], "iat": 1795607615, "exp": 1795608515 }
```

---

## 2. Keycloak: what it is and why we use it

**Keycloak is an Identity Provider (IdP)**: a separate server whose only job is to manage users
and log them in. Applications stop handling passwords themselves and instead **trust tokens
issued by Keycloak**. It speaks the standard protocols **OAuth 2.0** (authorization: "this
client may call this API") and **OpenID Connect** (OIDC, authentication on top of OAuth 2.0:
"this is who the user is", with an ID token and standard claims such as `email`).

Goals in VROS:

1. **Centralised identity.** One place for users, passwords, roles, password policies,
   2-factor authentication, account locking, "forgot password", social login (Google, GitHub),
   company directories (LDAP/Active Directory). VROS gets all of this without writing it.
2. **Single Sign-On.** Several applications (VROS API, a future web UI, the OptimizationWorker,
   admin tools) share one login.
3. **VROS never sees the password** of Keycloak users. It only verifies a signed token.
   Less sensitive data in VROS, smaller attack surface.
4. **Standard, interoperable flows** instead of a home-made login protocol.
5. **Role mapping.** Roles are assigned in Keycloak (realm roles `ADMIN`, `DRIVER`,
   `CUSTOMER`) and mapped by `KeycloakJwtAuthenticationConverter` to Spring's `ROLE_*`
   authorities, so `@PreAuthorize("hasRole('ADMIN')")` works unchanged.

VROS's own `/api/auth/login` is kept as well (Lab 6 Homework requires it); in a real system you
would usually choose one.

### Roles in this setup

- **VROS = Resource Server** – owns the data, accepts and verifies access tokens.
- **Keycloak = Authorization Server / IdP** – authenticates users, issues tokens.
- **Clients** – the programs that obtain tokens for a user:
  - `vros-swagger` – Swagger UI in the browser; **Authorization Code flow + PKCE**
  - `vros-cli` – curl/Postman; **Resource Owner Password flow** (demo only)

### How VROS verifies a Keycloak token

1. Reads `iss` → it is Keycloak's issuer → uses the Keycloak verifier (`TrustedIssuers`).
2. Downloads Keycloak's **public keys** once from the JWK Set URL
   (`.../protocol/openid-connect/certs`) and checks the RS256 signature. Keycloak signs with
   its private key, which never leaves Keycloak; anybody can verify, nobody else can sign.
3. Checks `exp` and that `iss` matches exactly.
4. Maps `realm_access.roles` → `ROLE_*`, and `email` → user name.

Keycloak does **not** need to be running for VROS to start; the keys are fetched on the first
Keycloak token.

### OIDC flows

**Authorization Code + PKCE (the recommended flow for browser/mobile apps)** – used by Swagger UI:

```
Browser (Swagger UI)          Keycloak                         VROS API
  | 1. redirect to /auth with client_id, redirect_uri,
  |    code_challenge = SHA256(random code_verifier)
  |----------------------------->|
  |        2. login page: user types username + password (on KEYCLOAK, not VROS)
  | 3. redirect back with a short-lived ?code=...
  |<-----------------------------|
  | 4. POST /token  code + code_verifier
  |----------------------------->|  checks SHA256(verifier) == challenge
  | 5. access_token (+ id_token, refresh_token)
  |<-----------------------------|
  | 6. GET /api/... Authorization: Bearer access_token ------------------>|  verify signature,
  |                                                                       |  iss, exp, roles
```
PKCE protects the code: someone who intercepts it cannot exchange it without the
`code_verifier`, which never left the browser.

**Resource Owner Password Credentials** – used by `vros-cli` for curl demos: the client sends
username + password directly to Keycloak's token endpoint. Simple, but the client sees the
password, so OAuth 2.1 removes it; enabled here only for testing.

**Client Credentials** (not configured yet) – service-to-service, no user. A candidate for the
OptimizationWorker calling VROS.

### Linking Keycloak users to VROS data

Keycloak knows *who* someone is; VROS stores *domain data* (a customer's address, a driver's
vehicle). They are linked by **e-mail**. The realm contains `admin@vros.local`,
`driver@vros.local` and `customer@vros.local`. Role-protected endpoints work right away; the
`/me` endpoints need a matching profile in VROS (register `customer@vros.local` via
`POST /api/auth/register/customer` first).

---

## 3. Running and trying it

```bash
cd VehicleRegulationProject
docker compose up -d              # Keycloak on http://localhost:8180 (admin console: admin / admin)
```
The `vros` realm is imported from `keycloak/vros-realm.json` on first start.

Get a Keycloak token with curl (password flow, `vros-cli` client):
```bash
curl -s -X POST http://localhost:8180/realms/vros/protocol/openid-connect/token \
  -d grant_type=password -d client_id=vros-cli \
  -d username=admin -d password=admin123 -d scope="openid email"
```
Use its `access_token` against VROS:
```bash
curl -i http://localhost:8080/api/vehicles -H "Authorization: Bearer <access_token>"
```

In the browser: open `http://localhost:8080/swagger-ui.html` → **Authorize** → *Keycloak* →
tick the scopes → *Authorize* → log in on the Keycloak page → calls from Swagger now carry the
Keycloak token.

### Profiles
- **dev**: no token → requests run as a fake ADMIN (`DevAuthenticationFilter`). A token that
  *is* sent is still verified (a forged one gives 401) and its user/roles are used, so role
  rules can be tested in dev.
- **prod**: everything except `/`, `/api/auth/**` and the API docs requires a valid token.

### Production notes (not done in this lab)
Override the HS256 secret with an environment variable, run Keycloak with `start` (HTTPS, real
database, fixed hostname), validate the `aud` (audience) claim, and remove the password-flow
client.
