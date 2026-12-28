# Day 35 – Project Build Day

## 1. Objective

Complete the consolidation and code review of the Kanban Task Service as the first domain service.

This work focuses on Spring Boot architecture, validation, exception handling, JPA persistence, transactional operations, concurrency handling, and OpenAPI documentation.

## 2. Project Information

**Main project:** `Project/kanban-project`

**Service:** `task-service`

**Service location:** `Project/kanban-project/task-service`

**Application port:** `8083`

**Database:** PostgreSQL – `kanban_task_db`

## 3. Implementation Overview

### Spring Boot Architecture
- Layered architecture using Controller, Service, Repository, Entity, and DTO layers.
- Constructor-based dependency injection.
- RESTful API endpoints.
- Request and response DTOs to avoid exposing JPA entities directly.

### Validation and Error Handling
- Jakarta Bean Validation annotations.
- `@Valid` request validation.
- Validation groups for full replacement and partial updates.
- Custom `@ValidTaskPatch` validator.
- Global exception handling using `@RestControllerAdvice`.
- RFC 7807 ProblemDetail responses.
- Field-level validation errors.
- Appropriate HTTP status codes for validation, missing resources, conflicts, and unexpected errors.

### JPA and Transaction Management
- Spring Data JPA repositories.
- PostgreSQL persistence.
- Flyway database migration.
- Transactional write operations.
- Read-only transactions for read operations.
- Optimistic locking using `@Version`.
- Pagination and sorting.

### API Documentation
- OpenAPI 3 documentation.
- Swagger UI using springdoc-openapi.
- Documented endpoint descriptions and response codes.
- Status-specific error examples.

## 4. Important API Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/projects/{projectId}/tasks` | Retrieve project tasks |
| POST | `/api/v1/projects/{projectId}/tasks` | Create a task |
| GET | `/api/v1/tasks/{taskId}` | Retrieve a task |
| PUT | `/api/v1/tasks/{taskId}` | Replace a task |
| PATCH | `/api/v1/tasks/{taskId}` | Partially update a task |
| DELETE | `/api/v1/tasks/{taskId}` | Delete a task |
| PATCH | `/api/v1/tasks/{taskId}/status` | Update task status |
| PATCH | `/api/v1/tasks/{taskId}/assignee` | Update task assignee |

Additional health and information endpoints are also documented.

## 5. Swagger and OpenAPI Verification

**Swagger UI:**

`http://localhost:8083/swagger-ui/index.html`

**OpenAPI JSON:**

`http://localhost:8083/v3/api-docs`

Live verification results:

| Verification | Result |
|---|---|
| OpenAPI paths | 9 |
| OpenAPI operations | 13 |
| HTTP 400 example | BadRequest |
| HTTP 409 example | Conflict |
| HTTP 500 example | InternalServerError |
| Error media type | `application/problem+json` |
| Success media type | `application/json` |
| Swagger UI HTTP status | 200 |

The shared ProblemDetail schema no longer contains a misleading global HTTP 409 example. Examples are documented at the individual response level.

## 6. Code Review Improvements

The review identified and addressed the following documentation issues:

1. Removed the global HTTP 409 example from the shared ProblemDetail schema.
2. Added a status-specific HTTP 400 validation example.
3. Added a status-specific HTTP 409 version-conflict example.
4. Added a generic HTTP 500 unexpected-error example.
5. Standardized documented success and error response media types.
6. Added regression tests to prevent these documentation issues from returning.

See `CODE-REVIEW.md` for the detailed findings and resolutions.

## 7. Test Results

**Test command:**

```powershell
mvn.cmd -f Project\kanban-project\task-service\pom.xml test
```

Verified results:

| Metric | Result |
|---|---:|
| Tests run | 21 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build | SUCCESS |

Additional live verification:

- Task Service started successfully.
- PostgreSQL connection succeeded.
- Flyway migration validation succeeded.
- Actuator health returned `UP`.
- Swagger UI returned HTTP 200.
- Live OpenAPI response examples were verified.

## 8. Evidence Screenshots

All evidence is stored in the `evidence/` directory.

| Screenshot | Description |
|---|---|
| `01-task-service-swagger-overview.png` | Swagger UI and documented endpoints |
| `02-task-service-openapi-responses.png` | HTTP 400, 409 and 500 examples |
| `03-task-service-health.png` | Actuator health verification |
| `04-task-service-test-results.png` | Maven test results |

## 9. AI Assistance

GitHub Copilot assisted with OpenAPI configuration improvements and regression test implementation.

The changes were subsequently reviewed and verified through Git diff inspection, Maven tests, and live API documentation checks.

See `AI-USAGE.md` for the AI usage record.

## 10. Code Review Status

An AI-assisted code review and manual verification were completed.

The HCL daily task also requests a partner code review. A separate human partner review and PR review comments have not yet been recorded.

No partner approval or completed PR is claimed.

## 11. Completion Summary

The Task Service has passed the current automated test suite and live verification checks for validation documentation, error response examples, service health, and Swagger accessibility.

**Planned Git commit message:**

`day-35: project-build-day`
