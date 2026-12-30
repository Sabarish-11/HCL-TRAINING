# Day 38 — JWT Authentication

## Objective

Implement and test a database-backed JWT authentication flow with:

- Short-lived access tokens
- Refresh-token rotation
- Logout revocation
- BCrypt password verification
- Stateless Spring Security
- USER and ADMIN roles
- Tamper and expiry rejection

## Standalone Project

Run:

```powershell
cd Daily_Tasks\day-38-jwt-authentication
mvn.cmd spring-boot:run
```

Set a signing key before production use:

```powershell
$env:DAY38_JWT_SECRET = "replace-with-a-random-secret-of-at-least-32-bytes"
mvn.cmd spring-boot:run
```

The application listens on port 8085. H2 test configuration is separate and requires no PostgreSQL credentials.

## Configuration

| Setting | Value |
|---|---|
| Access-token lifetime | Exactly 300 seconds (5 minutes) |
| Refresh-token lifetime | 24 hours by default |
| Password encoding | BCrypt |
| Access authentication | Stateless JWT `Authorization: Bearer <token>` |
| Refresh storage | SHA-256 hash only; raw refresh values are not stored |

Never use a default or source-controlled production signing secret. The key must be at least 32 bytes.

## Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/auth/login` | Authenticate and issue access and refresh tokens |
| POST | `/auth/refresh` | Validate and rotate a refresh token |
| POST | `/auth/logout` | Revoke the submitted refresh session |
| GET | `/protected/profile` | Test authenticated access |

Example login:

```json
{
  "username": "student",
  "password": "replace-with-test-password"
}
```

Example response:

```json
{
  "accessToken": "<short-lived-access-token>",
  "refreshToken": "<rotating-refresh-token>",
  "tokenType": "Bearer",
  "username": "student",
  "role": "USER",
  "expiresInSeconds": 300
}
```

## Authentication Flow

```mermaid
sequenceDiagram
    actor Client
    participant Auth as Auth Service
    participant DB as Database
    participant Task as Task Service

    Client->>Auth: POST /api/auth/login
    Auth->>DB: Validate user and BCrypt password
    DB-->>Auth: User + role
    Auth->>DB: Store hashed refresh session
    Auth-->>Client: Access token (300 seconds) + refresh token
    Client->>Task: Authorization Bearer access token
    Task->>Task: Validate JWT signature, subject, expiry, jti and claims
    Task->>Task: Derive username and enforce owner/Admin policy
    Task-->>Client: Task response or 403/404
    Client->>Auth: POST /api/auth/refresh
    Auth->>DB: Validate hash, expiry and revoked state
    Auth->>DB: Revoke old session, store replacement hash
    Auth-->>Client: New access and refresh tokens
    Client->>Auth: POST /api/auth/logout
    Auth->>DB: Revoke refresh session and matching access jti if supplied
    Auth-->>Client: 204 No Content
```

## JWT Structure

- **Header:** algorithm and key identifier metadata.
- **Payload:** `sub`, `role`, `token_type=access`, `jti`, `iat`, and `exp`.
- **Signature:** HMAC signing using the shared configured secret.

The access token expires exactly 300 seconds after issuance. JJWT validates signature and expiry. Application code also rejects missing subject, JTI, expiration, or access-token type.

## Refresh and Logout

- Refresh tokens are cryptographically random and stored only as SHA-256 hashes.
- Refresh succeeds once; successful refresh revokes the old session and issues a replacement.
- Reusing an old refresh token returns 401.
- Expired refresh tokens return 410 in the main Auth implementation.
- Logout revokes the refresh session.
- When an access token is supplied, the Auth Service stores its JTI in a revocation table for immediate rejection by the Auth filter.

Task Service remains stateless but checks each access-token JTI through an internal Auth Service revocation endpoint. Revocation lookup failures are fail closed, and the internal endpoint requires `KANBAN_REVOCATION_INTERNAL_KEY`. Logout therefore rejects the old access token in both Auth and Task services immediately.

## Tests

```powershell
mvn.cmd test
```

The suite covers login, refresh, rotation, logout, invalid refresh tokens, unauthorized access, tampered tokens, expired tokens, missing expiry, and exact 300-second expiry.
