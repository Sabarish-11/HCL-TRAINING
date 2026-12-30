# Day 37 - Authentication and Authorization

## Overview

Day 37 secures the Kanban Auth and Task services with Spring Security. Auth Service authenticates users and signs JWTs. Task Service independently validates the same signed JWT, so the services do not share HTTP sessions or a database security context.

## Authentication vs authorization

- Authentication verifies credentials and establishes a principal.
- Authorization compares the principal's roles/authorities against a requested operation.
- JWT claims carry the username and role across service boundaries.

## Spring Security concepts

- `SecurityFilterChain` defines public paths, protected paths, stateless sessions, JWT filtering, and 401/403 handlers.
- `UserDetailsService` loads a database user and exposes role authorities.
- `BCryptPasswordEncoder` creates salted BCrypt hashes and compares them during login.
- Roles are domain values (`USER`, `ADMIN`) mapped to authorities (`ROLE_USER`, `ROLE_ADMIN`).
- `@PreAuthorize` performs method authorization. Task reads and normal mutations require USER or ADMIN; deletion requires ADMIN.

## Trust model

Auth Service signs tokens with `KANBAN_JWT_SECRET`. Task Service uses the identical secret only to verify signature and expiry. A token is valid only when:

- the signature is valid,
- the token is not expired,
- `sub` is present,
- `role` is exactly `USER` or `ADMIN`.

Keep the secret in environment variables and rotate it through an operational rollout. This shared-secret model is appropriate for a small trusted deployment; key rotation and revocation need a production identity provider in larger systems.

No SQL database is required for security tests. Auth tests use H2; Task tests use H2 and MockMvc security context support.

## Examples

Register and log in as USER:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/auth/register -ContentType application/json `
  -Body '{"username":"day37user","email":"day37@example.com","password":"SecurePassword123!"}'
$login = Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/auth/login -ContentType application/json `
  -Body '{"username":"day37user","password":"SecurePassword123!"}'
$headers = @{ Authorization = "Bearer $($login.accessToken)" }
Invoke-RestMethod -Headers $headers -Uri http://localhost:8083/api/v1/tasks/501
```

USER may create, read, update, and change task status/assignee. USER deletion is forbidden:

```powershell
Invoke-RestMethod -Method Delete -Headers $headers -Uri http://localhost:8083/api/v1/tasks/501
# 403 Forbidden
```

For ADMIN, log in with an account assigned `ADMIN` in the Auth database and use the returned token:

```powershell
$headers = @{ Authorization = "Bearer $adminToken" }
Invoke-RestMethod -Method Delete -Headers $headers -Uri http://localhost:8083/api/v1/tasks/501
# 204 No Content
```

Without `Authorization`, protected Task endpoints return 401. Authenticated callers without the required role receive 403.

## Test coverage

- BCrypt encoding and match verification
- Database-backed user lookup and role authorities
- Registration, successful login, duplicate registration, validation, and bad-login JSON errors
- Unauthenticated Task requests return 401
- USER read access and delete denial
- ADMIN delete access
- Existing task CRUD, validation, pagination, optimistic locking, and concurrent-update behavior

## Live verification status

The PostgreSQL ports 5432 and 5433 listen locally, but live service startup could not be completed because runtime credentials are not configured:

- Auth Service requires `KANBAN_AUTH_DB_URL`, `KANBAN_AUTH_DB_USERNAME`, and `KANBAN_AUTH_DB_PASSWORD`. The live attempt failed at Flyway startup because no SCRAM password was supplied.
- Task Service requires `KANBAN_TASK_DB_URL`, `KANBAN_TASK_DB_USERNAME`, and `KANBAN_TASK_DB_PASSWORD`. The live attempt failed with password authentication for the unresolved `KANBAN_TASK_DB_USERNAME` placeholder.
- Both services require the same `KANBAN_JWT_SECRET` value. The temporary verification attempt supplied a runtime-only secret of at least 32 bytes; it was not written to source or test configuration.

No live PostgreSQL registration, login, or cross-service request was reported as successful. The completed Maven suites are the verified security evidence. Live startup processes were stopped and neither service remains listening on 8081 or 8083.

## Deployment and CORS model

Auth and Task are independent Spring Boot applications. The deployment trusts bearer JWTs signed with the same HMAC secret. There is no shared HTTP session and no database-backed token table. Configure HTTPS and restrict network exposure with the deployment gateway.

No CORS configuration is defined in either service. Browser-origin support is therefore not enabled by application code, and no arbitrary origins or credentials are allowed by the implementation.
