# Kanban Project — Sprint 3 Review and Swagger Demo

## Sprint 3 Summary

Sprint 3 delivered and demonstrated the Task Service REST foundation:

- Versioned task-management endpoints.
- CRUD and workflow operations.
- Project-scoped task listing and retrieval.
- Jakarta Bean Validation and validation groups.
- RFC 7807-style ProblemDetail error responses.
- JPA persistence with PostgreSQL/Flyway.
- Optimistic locking with task versions.
- Spring Boot Actuator health and information endpoints.
- OpenAPI 3 and Swagger UI configuration.
- JUnit 5, MockMvc, repository, profile, validation, and concurrent-update tests.

The Auth Service currently has user entities, repositories, collection/map utilities, security/JWT classes, and tests, but no REST controller or Swagger/OpenAPI configuration in the source tree. Authentication HTTP endpoints remain proposed and must not be presented as implemented.

## Service Inventory

| Service | Port | Implemented HTTP surface |
|---|---:|---|
| Auth Service | 8080 default | No REST controller source found; no Actuator or Swagger dependency found |
| Task Service | 8083 default/dev | Health, info, task CRUD and workflow APIs, Actuator, Swagger/OpenAPI |
| Task Service prod profile | 8084 | Same Task API and Actuator exposure where profile configuration is applied |

Task Swagger UI:

```text
http://localhost:8083/swagger-ui/index.html
```

Task OpenAPI JSON:

```text
http://localhost:8083/v3/api-docs
```

## Verified Task API Surface

| Method | Endpoint | Verification |
|---|---|---|
| GET | `/api/tasks/health` | Implemented and controller-tested |
| GET | `/api/tasks/info` | Implemented and controller-tested |
| GET | `/actuator/health` | Implemented and configured; Swagger customizes it |
| GET | `/actuator/info` | Implemented and configured; Swagger customizes it |
| POST | `/api/v1/projects/{projectId}/tasks` | Implemented and controller-tested |
| GET | `/api/v1/projects/{projectId}/tasks` | Implemented and controller-tested |
| GET | `/api/v1/projects/{projectId}/tasks/{taskId}` | Implemented and controller-tested |
| GET | `/api/v1/tasks/{taskId}` | Implemented and controller-tested |
| PUT | `/api/v1/tasks/{taskId}` | Implemented and controller-tested |
| PATCH | `/api/v1/tasks/{taskId}` | Implemented and controller-tested |
| PATCH | `/api/v1/tasks/{taskId}/status` | Implemented and controller-tested |
| PATCH | `/api/v1/tasks/{taskId}/assignee` | Implemented and controller-tested |
| DELETE | `/api/v1/tasks/{taskId}` | Implemented and controller-tested |

The Swagger/OpenAPI test suite verifies status-specific ProblemDetail media types and examples. The Task Resource test suite also verifies Swagger UI availability and `/v3/api-docs` generation.

## Five-Minute Swagger Demo

1. **0:00-0:45 — Introduction:** introduce Auth and Task services and the microservice boundary.
2. **0:45-1:15 — Swagger:** open Task Swagger UI and generated OpenAPI JSON.
3. **1:15-2:45 — Success:** call health, create a task, list project tasks, and update status or assignee.
4. **2:45-3:45 — Errors:** show blank-title 400 validation, unknown task 404, and stale-version 409 conflict.
5. **3:45-4:30 — Architecture:** explain controller, service, repository, DTO, JPA, Flyway, and optimistic locking.
6. **4:30-5:00 — Close:** summarize delivered value and distinguish proposed Auth APIs from implemented Task APIs.

Example create request:

```json
{
  "title": "Design login page",
  "description": "Create login UI",
  "priority": "HIGH"
}
```

## Validation and Error Handling

- Invalid create, PUT, PATCH, status, and assignee requests return `application/problem+json`.
- Field validation uses Jakarta Bean Validation.
- General PATCH requires at least one editable field.
- PUT requires all full-replacement fields.
- Missing tasks return 404.
- Stale versions return 409.
- OpenAPI documents 400, 404, 409, and generated 500 examples at applicable operations.

## Retrospective

### What went well

- Task CRUD and workflow behavior are implemented and tested.
- DTOs and centralized error handling improve API consistency.
- JPA/Flyway persistence and optimistic locking are demonstrable.
- Swagger is connected to real annotations and a generated runtime contract.

### What needs improvement

- Auth has no REST HTTP boundary or Swagger configuration.
- Auth application tests need database isolation.
- The API design document must continue to separate proposed and implemented work.
- A one-command live demo setup would reduce setup risk.

### Actionable improvements

- Finalize the Auth HTTP contract.
- Add isolated Auth tests and Swagger only after Auth controllers exist.
- Protect Task mutations after a security contract is agreed.
- Automate disposable-task Swagger smoke tests.

## Sprint 4 Backlog

| Priority | Backlog item | Acceptance criteria |
|---|---|---|
| P0 | Implement Auth REST contract | Registration/login endpoints return DTO responses and safe errors; passwords are never exposed. |
| P0 | Isolate Auth tests | Auth tests run without developer-local PostgreSQL credentials. |
| P0 | Add Auth validation tests | Duplicate, missing, malformed, and unauthorized cases are tested. |
| P1 | Add Auth Swagger/OpenAPI | Implemented endpoints appear only after controllers exist. |
| P1 | Integrate Task authorization | Valid JWT permits approved mutations; invalid/forbidden requests are documented and tested. |
| P1 | Add repeatable demo smoke check | Health, Swagger UI, OpenAPI, create, validation, 404, and 409 checks pass. |
| P2 | Implement Project APIs | Contract, persistence, tests, and Swagger are complete before endpoints are advertised. |

This plan is realistic for the current architecture and does not claim project, member, subtask, sprint, label, comment, or activity APIs as implemented.
