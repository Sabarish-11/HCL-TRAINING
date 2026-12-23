# Assignment 07 - Spring Security and JWT

## 1. Assignment Objectives

- Explain login and protected-request flow in a token-based application.
- Configure a public login endpoint and protected endpoints.
- Apply role-based access for `ADMIN` and `STUDENT`.
- Explain token expiry, signature validation, and refresh-token risks.
- Review an intentionally weak security configuration and identify missing controls.

## 2. Technologies

- Java 21 and Apache Maven
- Spring Boot 4.2.0, Spring MVC, Spring Security, and Jakarta Validation
- JJWT 0.12.6 (HS256 signing and verification)
- Spring Boot Test and MockMvc

The test users are synthetic in-memory users. Their passwords are encoded with BCrypt when the application starts. This is a learning example, not a production identity store.

## 3. Architecture

`AuthController` accepts validated credentials and delegates password verification to Spring Security's `AuthenticationManager`. On success, `JwtService` issues a signed JWT containing the username and role, with an expiry 15 minutes after issuance. `JwtAuthenticationFilter` validates bearer tokens before protected requests and installs the resulting authorities in Spring Security's context. `SecurityConfiguration` uses stateless sessions and applies URL role rules.

The signing key is provided as Base64 through `JWT_SECRET_BASE64`. It must decode to at least 32 bytes for HS256. There is no default key; startup fails if the setting is missing or too short. Generate a local test value with a secure random generator, for example `openssl rand -base64 32`, and keep it outside source control. Do not use the synthetic test key from automated tests outside tests.

## 4. Authentication Flow

```mermaid
sequenceDiagram
    actor User
    participant API as Spring Boot API
    participant Auth as AuthenticationManager
    participant JWT as JwtService
    User->>API: POST /api/auth/login (username, password)
    API->>Auth: Verify credentials against BCrypt hash
    alt Credentials invalid
        Auth-->>API: Authentication failure
        API-->>User: 401 Unauthorized
    else Credentials valid
        Auth-->>API: Authenticated user and role
        API->>JWT: Create signed HS256 token (15 minute expiry)
        JWT-->>API: Access token
        API-->>User: 200 OK (Bearer token)
    end
    User->>API: Protected request with Authorization: Bearer token
    API->>JWT: Verify signature, claims, and expiry
    alt Token invalid or expired
        API-->>User: 401 Unauthorized
    else Token valid
        API->>API: Authorize role for requested endpoint
        alt Role is allowed
            API-->>User: 200 OK
        else Role is insufficient
            API-->>User: 403 Forbidden
        end
    end
```

## 5. Endpoints and Roles

| Method | Endpoint | Access | Result |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Returns a signed bearer access token; invalid credentials receive 401. |
| GET | `/api/students/me` | `ADMIN`, `STUDENT` | Returns the authenticated username and role. |
| GET | `/api/admin/students` | `ADMIN` | Returns the sample student list. A student receives 403. |

Other paths are denied. Missing or invalid credentials on protected paths receive 401. A valid token without the required authority receives 403.

Synthetic local credentials for manual exercises:

| Username | Password | Role |
|---|---|---|
| `admin` | `AdminTest!2026` | ADMIN |
| `student` | `StudentTest!2026` | STUDENT |

These are test-only credentials and must never be reused for a real account.

## 6. JWT Signature, Expiry, and Refresh Risks

The token uses HS256, a keyed HMAC signature. Every protected request is parsed with the configured verification key; a malformed token or a signature that does not verify is rejected. A signature protects token integrity and authenticity, but does not encrypt the claims. Do not put secrets or sensitive personal data in the payload.

The issued access token expires after 900 seconds. The parser enforces the `exp` claim; expired tokens cannot authenticate a request. Short expiry limits the time a stolen access token can be used, but does not revoke an otherwise valid token early. TLS is needed in deployment to protect credentials and bearer tokens in transit.

This assignment does not implement refresh tokens. Refresh tokens can extend an attacker's access after theft, can be replayed, and are high-value credentials if stored or logged insecurely. A real refresh design needs protected storage, rotation, reuse detection, revocation, and careful session invalidation.

## 7. Review of a Deliberately Insecure Configuration

Consider this sample:

```java
http.csrf(csrf -> csrf.disable())
    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));
```

| Weakness or missing control | Risk | Recommended correction |
|---|---|---|
| `anyRequest().permitAll()` grants anonymous access everywhere. | Protected data and actions are exposed. | Require authentication by default and allowlist only intended public routes. |
| No role rules are present. | A student can call administrator operations. | Apply explicit role requirements and test both allowed and denied cases. |
| No JWT verification filter is configured. | Bearer tokens are ignored or can be trusted without validation. | Verify signature, expiry, and required claims on every protected request. |
| No issuer, audience, or claim policy is checked. | A valid token minted for another service or purpose could be accepted. | Define and validate issuer/audience and required claims when those boundaries apply. |
| `IF_REQUIRED` enables server sessions. | Authentication state can persist outside the intended stateless token model. | Use stateless session creation for bearer-token APIs. |
| No login throttling or abuse control is shown. | Password guessing can continue unchecked. | Add rate limiting, monitoring, and appropriate lockout or challenge controls. |
| Disabling CSRF is unsafe if browser cookies authenticate requests. | Cross-site requests may perform actions using ambient credentials. | Disable CSRF only for a stateless API that authenticates exclusively with explicitly supplied bearer headers; retain protection for cookie-based flows. |
| No safe signing-key configuration is shown. | A hardcoded or weak key lets attackers forge tokens. | Load a random key of at least 256 bits from a secret manager or protected environment configuration and rotate it. |

## 8. Security Review Checklist

- [x] Passwords are stored as BCrypt hashes, not plaintext.
- [x] Signing secret is external configuration; startup rejects missing or undersized keys.
- [x] JWT algorithm is fixed to HS256; signature is verified on each protected request.
- [x] Expiration is issued and enforced at 15 minutes.
- [x] Sessions are stateless.
- [x] Public login and protected endpoint rules are explicit; all other paths are denied.
- [x] ADMIN and STUDENT permissions are tested, including student denial at the admin endpoint.
- [x] Invalid, expired, malformed, and incorrectly signed tokens receive 401.
- [x] No password or bearer-token logging is implemented.
- [x] No refresh token is issued.
- [ ] Production HTTPS, rate limiting, persistent identity management, key rotation, and operational monitoring are outside this local demo and are required before deployment.

## 9. Run and Test

Set a local signing key before starting the service. In PowerShell, create a random value and set it only in the current shell:

```powershell
$bytes = [byte[]]::new(32)
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
mvn spring-boot:run
```

Run automated tests:

```bash
mvn test
```

Example login request (use only synthetic credentials):

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student","password":"StudentTest!2026"}'
```

Use the returned `accessToken` as `Authorization: Bearer <token>` when calling protected endpoints. Avoid saving or sharing the token.

## 10. Automated Test Coverage

`SecurityIntegrationTest` uses MockMvc and a test-only signing key. It covers both successful logins, invalid credentials, public login, missing/malformed/expired/incorrect-signature tokens, student profile access, student denial at the admin route, and administrator access to both protected routes. The tests do not require screenshots and do not use production credentials or secrets.

## 11. Evidence

The `evidence/` folder contains screenshots captured from actual endpoint and test runs:

- [01-live-api-endpoint-tests.png](evidence/01-live-api-endpoint-tests.png) shows successful STUDENT and ADMIN logins (HTTP 200), STUDENT profile access (HTTP 200), STUDENT denial at the admin endpoint (HTTP 403), and ADMIN access to the admin endpoint (HTTP 200).
- [02-automated-tests-passed.png](evidence/02-automated-tests-passed.png) shows the Maven test summary: 11 tests run, 0 failures, 0 errors, 0 skipped, and BUILD SUCCESS.

## 12. Conclusion

The project demonstrates stateless bearer-token authentication, HS256 signature and expiry validation, and role-based endpoint authorization. The review checklist identifies the extra controls needed before adapting the example for production.
