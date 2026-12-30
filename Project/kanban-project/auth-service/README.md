# Kanban Auth Service

The Auth Service provides database-backed authentication and issues JWT access tokens for the Kanban microservices.

## Security model

- Authentication proves who a caller is.
- Authorization decides whether that caller may perform an operation.
- Passwords are stored with BCrypt through Spring `PasswordEncoder`; plaintext passwords are never persisted.
- JPA persists users and their `USER` or `ADMIN` role in `app_user`.
- `DatabaseUserDetailsService` loads users and authorities from the database.
- `SecurityFilterChain` provides stateless JWT authentication.
- Roles are represented as authorities named `ROLE_USER` and `ROLE_ADMIN`.

## Configuration

Set environment variables before starting production or shared environments:

```powershell
$env:KANBAN_AUTH_DB_URL="jdbc:postgresql://localhost:5433/kanban_db"
$env:KANBAN_AUTH_DB_USERNAME="your_database_username"
$env:KANBAN_AUTH_DB_PASSWORD="your_database_password"
$env:KANBAN_JWT_SECRET="a-random-secret-of-at-least-32-bytes"
$env:KANBAN_JWT_EXPIRY_SECONDS="3600"
.\mvnw.cmd spring-boot:run
```

The same `KANBAN_JWT_SECRET` must be configured in Task Service. PostgreSQL, JWT secrets, and database passwords must not be hardcoded in source code.

## API

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a USER |
| POST | `/api/auth/login` | Public | Authenticate and receive a JWT |
| GET | `/api/auth/me` | Authenticated | Return the authenticated username and role |

Register:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/auth/register `
  -ContentType application/json `
  -Body '{"username":"day37user","email":"day37@example.com","password":"SecurePassword123!"}'
```

Login:

```powershell
$response = Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/auth/login `
  -ContentType application/json `
  -Body '{"username":"day37user","password":"SecurePassword123!"}'
$response.accessToken
```

Use `Authorization: Bearer <accessToken>` for `/api/auth/me`.

## Authentication flow

1. Registration validates input and encodes the password with BCrypt.
2. Login uses `AuthenticationManager` and `DatabaseUserDetailsService`.
3. Successful authentication creates a signed, expiring JWT containing `sub` and `role`.
4. Authenticated endpoints validate the JWT and load the database user.

Validation and authentication failures return JSON `ProblemDetail` responses.
