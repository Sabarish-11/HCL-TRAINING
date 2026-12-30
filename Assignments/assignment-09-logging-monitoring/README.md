# Assignment 09 - Logging and Monitoring

## Objective

Build an independent Spring Boot REST API that demonstrates SLF4J logging, Logback configuration, request correlation through MDC, centralized error handling, and basic production monitoring.

## Technologies

- Java 21
- Maven
- Spring Boot 4.2.0
- Spring MVC and Jakarta Bean Validation
- SLF4J and Logback
- Spring Boot Actuator
- JUnit 5 and MockMvc

The repository is in-memory, so no database or external service is required.

## Architecture

```text
assignment-09-logging-monitoring/
├── pom.xml
├── README.md
├── AI-USAGE.md
├── MONITORING-CHECKLIST.md
├── sample-logs/
│   └── sanitized-application.log
├── evidence/
└── src/
    ├── main/
    │   ├── java/com/hcl/assignment09/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── exception/
    │   │   ├── model/
    │   │   ├── repository/
    │   │   └── service/
    │   └── resources/
    └── test/java/com/hcl/assignment09/
```

The controller accepts and validates DTOs, the service applies application behavior, and the repository stores the data. Persistence entities are kept out of HTTP responses.

## Endpoints

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/api/students` | Create a student | `201 Created` |
| GET | `/api/students/{id}` | Find a student | `200 OK` |
| GET | `/actuator/health` | Check application health | `200 OK` |

Example request:

```json
{
  "name": "Test Student",
  "email": "test@example.com"
}
```

Example response:

```json
{
  "id": 1,
  "name": "Test Student"
}
```

Validation and missing student failures use the centralized JSON error format:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "email: Email must be valid",
  "path": "/api/students"
}
```

## Running the Application

From the project directory:

```powershell
cd Assignments\assignment-09-logging-monitoring
mvn.cmd spring-boot:run
```

PowerShell verification commands:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/students `
  -ContentType 'application/json' `
  -Headers @{ 'X-Correlation-ID' = 'valid-correlation-123' } `
  -Body '{"name":"Test Student","email":"test@example.com"}'

Invoke-RestMethod -Method Get -Uri http://localhost:8080/api/students/1 `
  -Headers @{ 'X-Correlation-ID' = 'valid-correlation-123' }

Invoke-RestMethod -Method Get -Uri http://localhost:8080/actuator/health
```

Use an invalid ID to test the `404` response:

```powershell
Invoke-RestMethod -Method Get -Uri http://localhost:8080/api/students/999999
```

## Running Tests

From the project directory:

```powershell
mvn.cmd test
```

Or from the repository root:

```powershell
mvn.cmd -f Assignments\assignment-09-logging-monitoring\pom.xml test
```

Test reports are written to `target/surefire-reports`.

## SLF4J versus Logback

SLF4J is the application-facing logging API. The code uses `LoggerFactory` and `Logger` to avoid coupling business code to a logging implementation. Logback is the logging implementation used by Spring Boot. `logback-spring.xml` controls console output and the format of recorded events.

## Log Levels

- **INFO**: normal application startup and successful operations. These events show the expected lifecycle and health of the service.
- **WARN**: invalid client input and validation failures. The request can be corrected and does not indicate an internal application failure.
- **ERROR**: repository or service failures that prevent the requested operation. These need diagnosis or operator attention.

The API does not log the request body and does not log student names or email addresses. This keeps routine diagnostics concise and reduces exposure of personal information.

## MDC and Correlation IDs

`CorrelationIdFilter` reads `X-Correlation-ID`. A valid ID contains only letters, digits, hyphens, or underscores and is 16–64 characters long. Invalid or missing values are replaced with a generated UUID. The filter adds the accepted value to SLF4J MDC under `correlationId`, adds it to the response header, and clears MDC in a `finally` block.

Logback's console pattern includes `%X{correlationId:-NO_CORRELATION}`. As a result, logs for one request can be traced by the same correlation ID. MDC is thread-local; clearing it prevents a request identifier from leaking into a later request.

## Logging Security and Privacy

Logs must never contain passwords, authorization headers, JWTs, access tokens, API secrets, or complete request bodies. The implementation logs only paths, controlled fields such as numeric student IDs, validation field names, and sanitized operational messages.

Incoming correlation IDs are validated before entering MDC to prevent control characters and log-injection text. Personal values should not be copied into logs unless a specific legal or operational requirement exists and they have been approved.

Each exception is logged once at the layer with enough context to diagnose it. The service catches infrastructure failures and logs an ERROR; the centralized handler creates the safe HTTP response without logging the same exception again.

## Monitoring

The monitoring checklist covers external availability, endpoint latency, error rate, process CPU and memory, disk capacity, and database/repository health. See [MONITORING-CHECKLIST.md](./MONITORING-CHECKLIST.md) for thresholds and verification steps.
