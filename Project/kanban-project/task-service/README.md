
# Kanban Task Service

## Overview

The Kanban Task Service is an independent Spring Boot microservice responsible for task management functionality in the Kanban application.

The service provides:
- Task creation, retrieval, replacement, partial updates, and deletion.
- Task status and assignee updates.
- Project-based task listing with pagination and status filtering.
- Nested project-based task retrieval.
- Project ownership validation for nested task resources.
- PostgreSQL persistence through Spring Data JPA and Flyway.
- Optimistic locking using task version numbers.
- Health and information endpoints.
- Environment-specific configuration.
- Spring Boot Actuator monitoring.
- Automated controller and application tests.

Task Service owns a separate `kanban_task_db` database. It stores project and assignee identifiers as values and does not create cross-service foreign keys or use Auth Service tables.

## Day 33 — Concurrent update verification

Task entities continue to use scalar `projectId` and `assignedTo` values because those identifiers are owned by separate services. The service retains its existing page/sort behavior, transactional update flow, expected-version check, and `@Version` field; no schema migration is needed.

`TaskConcurrentUpdateTests` launches two simultaneous HTTP PATCH requests from separate worker threads. Both submit expected version `0`; one update succeeds with HTTP 200, the competing stale update returns HTTP 409, and the persisted task ends at version `1`. The test uses the isolated H2 test database and does not constitute PostgreSQL live verification.

Run with `mvn.cmd test -q`. The final suite count is recorded in `Daily_Tasks/day-33-spring-data-jpa/README.md`.

## Technology Stack

| Technology | Version / Details |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.1 |
| Maven | 3.9.16 via Maven Wrapper |
| Spring Web MVC | REST API development |
| Spring Data JPA / Hibernate | Entity persistence and optimistic locking |
| PostgreSQL | Task Service database (`kanban_task_db`) |
| Flyway | Versioned schema migration |
| Spring Boot Actuator | Application monitoring |
| JUnit 5 | Automated testing |
| MockMvc | Controller testing |
| YAML | Application configuration |

## Project Structure

```text
task-service/
|-- .mvn/
|   `-- wrapper/
|       `-- maven-wrapper.properties
|-- src/
|   |-- main/
|   |   |-- java/com/hcltraining/task/
|   |   |   |-- controller/
|   |   |   |   |-- TaskController.java
|   |   |   |   `-- TaskResourceController.java
|   |   |   |-- entity/
|   |   |   |   `-- TaskEntity.java
|   |   |   |-- dto/
|   |   |   |   |-- TaskServiceHealthResponse.java
|   |   |   |   |-- TaskServiceInfoResponse.java
|   |   |   |   |-- TaskRequest.java
|   |   |   |   |-- TaskResponse.java
|   |   |   |   |-- TaskUpdateRequest.java
|   |   |   |   |-- TaskStatusUpdateRequest.java
|   |   |   |   |-- TaskAssigneeUpdateRequest.java
|   |   |   |   |-- TaskPageResponse.java
|   |   |   |   `-- TaskMapper.java
|   |   |   |-- model/
|   |   |   |   |-- Task.java
|   |   |   |   |-- TaskStatus.java
|   |   |   |   `-- TaskPriority.java
|   |   |   |-- service/
|   |   |   |   `-- TaskService.java
|   |   |   |-- repository/
|   |   |   |   `-- TaskRepository.java
|   |   |   `-- TaskServiceApplication.java
|   |   `-- resources/
|   |       |-- application.yaml
|   |       |-- application-dev.yaml
|   |       |-- application-prod.yaml
|   |       `-- db/migration/
|   |           `-- V1__create_task_table.sql
|   `-- test/
|       |-- java/com/hcltraining/task/
|       |   |-- TaskServiceApplicationTests.java
|       |   |-- TaskControllerTests.java
|       |   |-- TaskRepositoryTests.java
|       |   |-- TaskResourceControllerTests.java
|       |   |-- TaskServiceDevProfileTests.java
|       |   `-- TaskServiceProdProfileTests.java
|       `-- resources/application.properties
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
`-- README.md
```

## Application Architecture

The service follows a layered architecture.

### Controller Layer

**TaskController.java**
- Handles service health and information requests.
- Exposes existing health and info endpoints.

**TaskResourceController.java**
- Exposes versioned task-management REST endpoints.
- Handles path variables, query parameters, and JSON request bodies.
- Supports nested project task retrieval.
- Returns appropriate HTTP status codes.
- Delegates business operations to the service layer.

### Service Layer

**TaskService.java**
- Implements task creation and retrieval.
- Handles replacement and partial updates.
- Supports status and assignee changes.
- Provides project-based filtering and pagination.
- Retrieves individual tasks within their parent projects.
- Validates project ownership for nested task retrieval.
- Uses `TaskRepository` for persistent task storage.
- Checks task versions to prevent stale updates.

### DTO Layer

The DTO layer separates API request and response structures from the task model.

- TaskRequest
- TaskResponse
- TaskUpdateRequest
- TaskStatusUpdateRequest
- TaskAssigneeUpdateRequest
- TaskPageResponse
- TaskMapper
- TaskServiceHealthResponse
- TaskServiceInfoResponse

### Model Layer

**Task.java**

Represents a task with:
- ID
- Project ID
- Title
- Description
- Status
- Priority
- Assignee ID
- Version

**TaskStatus.java**
- TODO
- IN_PROGRESS
- IN_REVIEW
- DONE

**TaskPriority.java**
- LOW
- MEDIUM
- HIGH
- URGENT

## REST API

### Existing Service Endpoints

| HTTP Method | Endpoint | Description | Status |
|---|---|---|---|
| GET | `/api/tasks/health` | Service health | 200 OK |
| GET | `/api/tasks/info` | Service information | 200 OK |

### Task Management Endpoints

Base path: `/api/v1`

| HTTP Method | Endpoint | Description | Success Status |
|---|---|---|---|
| POST | `/projects/{projectId}/tasks` | Create a task | 201 Created |
| GET | `/projects/{projectId}/tasks` | List project tasks | 200 OK |
| GET | `/projects/{projectId}/tasks/{taskId}` | Retrieve a task within a project | 200 OK |
| GET | `/tasks/{taskId}` | Retrieve a task | 200 OK |
| PUT | `/tasks/{taskId}` | Replace task details | 200 OK |
| PATCH | `/tasks/{taskId}` | Partially update a task | 200 OK |
| PATCH | `/tasks/{taskId}/status` | Update task status | 200 OK |
| PATCH | `/tasks/{taskId}/assignee` | Update task assignee | 200 OK |
| DELETE | `/tasks/{taskId}` | Delete a task | 204 No Content |

### Create a Task

Request:

```http
POST /api/v1/projects/101/tasks
Content-Type: application/json
```

Request body:

```json
{
  "title": "Design login page",
  "description": "Create login UI",
  "priority": "HIGH"
}
```

Example response:

```json
{
  "id": 501,
  "projectId": 101,
  "title": "Design login page",
  "description": "Create login UI",
  "status": "TODO",
  "priority": "HIGH",
  "assigneeId": null,
  "version": 0
}
```

The endpoint returns `201 Created` and a `Location` header pointing to the individual task resource.

### List Project Tasks

Request:

```http
GET /api/v1/projects/101/tasks?status=TODO&page=0&size=10
```

Supported query parameters:

| Parameter | Default | Description |
|---|---|---|
| status | No filter | Filter tasks by status |
| page | 0 | Zero-based page number |
| size | 10 | Number of records per page (maximum 100) |

The response includes task records and pagination information.

### Retrieve a Task Within a Project

Request:

```http
GET /api/v1/projects/101/tasks/501
```

Retrieves a task only when it belongs to the specified project.

If the task does not exist or belongs to another project, the endpoint returns `404 Not Found`.

### Retrieve a Task

Request:

```http
GET /api/v1/tasks/501
```

Returns the task details when the task exists.

### Replace a Task

Request:

```http
PUT /api/v1/tasks/501
Content-Type: application/json
```

Request body:

```json
{
  "title": "Updated login page",
  "description": "Create responsive login UI",
  "status": "IN_PROGRESS",
  "priority": "URGENT",
  "version": 0
}
```

PUT replaces the task's editable details. The current version is required.

All editable fields must be provided.

### Partially Update a Task

Request:

```http
PATCH /api/v1/tasks/501
Content-Type: application/json
```

Request body:

```json
{
  "priority": "MEDIUM",
  "version": 1
}
```

PATCH updates only the supplied non-null fields.

Fields omitted from the request retain their existing values. The version is required to prevent stale updates.

A successful partial update increments the task version.

### Update Task Status

Request:

```http
PATCH /api/v1/tasks/501/status
Content-Type: application/json
```

Request body:

```json
{
  "status": "IN_PROGRESS",
  "version": 2
}
```

Updates the task status and increments its version.

### Update Task Assignee

Request:

```http
PATCH /api/v1/tasks/501/assignee
Content-Type: application/json
```

Request body:

```json
{
  "assigneeId": 5,
  "version": 3
}
```

Updates the task assignee.

Set `assigneeId` to `null` to unassign a task.

### Delete a Task

Request:

```http
DELETE /api/v1/tasks/501
```

Returns `204 No Content` when deletion succeeds.

## HTTP Error Handling

| Status | Meaning |
|---|---|
| 400 Bad Request | Invalid request, task ID, project ID, or pagination input |
| 404 Not Found | Requested task does not exist or does not belong to the specified project |
| 409 Conflict | Supplied task version is outdated |

## Optimistic Locking

Each task contains a version field.

- New tasks start at version 0.
- Successful updates increment the version.
- Update requests must supply the expected current version.
- A stale version returns `409 Conflict`.

This prevents older updates from silently overwriting newer changes.

## Storage

`TaskEntity` maps to the Flyway-managed `task` table. `TaskRepository` extends `JpaRepository` and provides project and project/status filtering with pageable results. The API orders results by ascending task ID and limits page size to 100.

Task IDs use a PostgreSQL identity sequence beginning at 501. The entity uses `@Version` for optimistic locking; update requests still supply the expected version and conflicts return HTTP 409. When an update leaves all task fields unchanged, the repository performs an atomic version compare-and-increment using the expected version, then refreshes the entity. Project and assignee IDs are scalar values, with no cross-service relationships.

Flyway creates the schema from `src/main/resources/db/migration/V1__create_task_table.sql`. Hibernate uses `ddl-auto=validate` and does not create or update the production schema.

## Spring Boot Actuator

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Reports application health |
| `/actuator/info` | Provides application information |

Only the health and info endpoints are exposed over HTTP.

Health details:
- Development: Component health details are visible.
- Production: Detailed component health information is hidden.

## Environment Configuration

The application uses separate YAML configuration files.

| Configuration | Server Port | Health Details |
|---|---:|---|
| application.yaml | 8083 | Hidden |
| application-dev.yaml | 8083 | Visible |
| application-prod.yaml | 8084 | Hidden |

The default database URL is `jdbc:postgresql://localhost:5432/kanban_task_db`. Configure the connection through these environment variables; keep the password out of source control and terminal transcripts:

```powershell
$env:KANBAN_TASK_DB_URL = "jdbc:postgresql://localhost:5432/kanban_task_db"
$env:KANBAN_TASK_DB_USERNAME = "your_local_database_username"
$securePassword = Read-Host "PostgreSQL password" -AsSecureString
$env:KANBAN_TASK_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
```

Set the variables in the terminal that will launch the app. The service configuration enables Flyway on application startup, so verify the target database before starting it.

### Run in Development

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Application URL:

```text
http://localhost:8083
```

### Run in Production

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Application URL:

```text
http://localhost:8084
```

### Verify Health Endpoints

```powershell
Invoke-RestMethod http://localhost:8083/api/tasks/health
Invoke-RestMethod http://localhost:8083/api/tasks/info
Invoke-RestMethod http://localhost:8083/actuator/health
```

## Automated Testing

The project includes eight test classes, using a test-only H2 database. Test startup disables Flyway and does not connect to PostgreSQL.

| Test Class | Test Cases |
|---|---:|
| TaskServiceApplicationTests | 1 |
| TaskControllerTests | 2 |
| TaskResourceControllerTests | 3 |
| TaskServiceDevProfileTests | 3 |
| TaskServiceProdProfileTests | 3 |
| TaskValidationControllerTests | 6 |
| TaskRepositoryTests | 1 |
| TaskConcurrentUpdateTests | 1 |
| **Total** | **20** |

### Run Tests

```powershell
.\mvnw.cmd test
```

### Verified Test Results

- Tests run: 20
- Failures: 0
- Errors: 0
- Skipped: 0
- Build result: SUCCESS

The task-management workflow tests cover:

- Task creation.
- Project-based task listing.
- Individual task retrieval.
- Nested project task retrieval.
- Project ownership validation.
- Full task replacement.
- PATCH partial updates.
- Verification that omitted PATCH fields remain unchanged.
- Task status updates.
- Task assignee updates.
- Stale-version conflict handling.
- Task deletion.
- Bean Validation for create, PUT, PATCH, status, and assignee request DTOs.
- ProblemDetail validation, not-found, and version-conflict responses.
- PATCH-specific validation that preserves optional fields and requires at least one editable field.
- Repository persistence, project/status filters, page totals, ordering, and retrieval.
- Two simultaneous HTTP updates using the same expected version, with one 200 response, one 409 response, and final persisted version 1.

## Build the Application

To package the application:

```powershell
.\mvnw.cmd package
```

The generated JAR file is created under the `target` directory.

## Current Implementation Scope

### Implemented

- Spring Boot microservice setup.
- Task model and enums.
- Request and response DTO records.
- DTO mapping.
- Nine versioned task-management endpoints.
- Nested project task retrieval.
- Project ownership validation.
- JPA task persistence through `TaskRepository`.
- Flyway PostgreSQL migration and Hibernate schema validation configuration.
- Project task filtering and pagination.
- Full and partial task updates.
- Optimistic locking.
- Existing health and info endpoints.
- Development and production profiles.
- Actuator monitoring.
- Automated application, controller, and profile tests.
- Jakarta Bean Validation and centralized ProblemDetail error handling.
- Custom `@ValidTaskPatch` rule mirroring the existing no-empty-update service invariant.

### Planned for Future Development

- Authentication and authorization integration.
- Integration with other Kanban services.
- Further business-specific validations as additional domain rules are introduced.

## Kanban Project Integration

Task Service is located inside:

```text
Project/kanban-project/task-service/
```

It is maintained independently from the Auth Service and owns the separate `kanban_task_db` PostgreSQL database.

The service provides the first task-management API implementation for the Kanban application.

## Day 32 Verification Evidence

All Day 32 screenshots for both Books API and Task Service are kept in the shared folder:

```text
Daily_Tasks/day-32-spring-data-jpa/evidence/
```

Task Service evidence files are `06-task-service-postgresql-started.png`, `07-kanban-swagger-create-task.png`, `08-kanban-get-tasks.png`, `09-kanban-put-version-increment.png`, `10-kanban-stale-version-conflict.png`, `11-kanban-patch-version-increment.png`, and `12-kanban-postgres-record.png`. PostgreSQL persistence after an application restart was verified separately for the prior Day 32 implementation; no Day 33 live PostgreSQL verification or restart screenshot was captured. The current Task Service suite passed 20 tests with 0 failures, 0 errors, and 0 skipped, using test-only H2 with Flyway disabled.

## Day 29 Updates

As part of RESTful API Development Part 2:

- Added nested project task retrieval.
- Added project ownership validation for nested task retrieval.
- Verified partial updates preserve fields that are not supplied.
- Extended controller integration tests.
- Verified all 10 automated tests pass successfully.

## Day 30 Updates

- Added Jakarta Bean Validation constraints to all task request DTOs.
- Used validation groups to require complete PUT fields while keeping PATCH properties optional.
- Added `@ValidTaskPatch`, requiring at least one editable field in a general PATCH. This formalizes the existing service rule; the version field alone does not count as an update.
- Added centralized ProblemDetail responses with field-level errors for validation failures.
- Preserved 400 invalid-request, 404 missing-task, and 409 stale-version semantics.
- Set the default service port to 8083, matching the Day 30 Postman collection. The `dev` profile also uses 8083 and `prod` remains on 8084.
- Extended controller coverage and verified all 16 tests pass.
- Extended the existing Postman collection with validation, custom-rule, partial-update, not-found, and stale-version scenarios.

### Day 30 validation examples

Validation errors use the `application/problem+json` media type and include a `fieldErrors` array:

```json
{
  "type": "about:blank",
  "title": "Request validation failed",
  "status": 400,
  "detail": "One or more request fields are invalid.",
  "instance": "/api/v1/projects/101/tasks",
  "fieldErrors": [
    { "field": "title", "message": "Task title is required" }
  ]
}
```

Missing tasks return 404 ProblemDetail. A stale task version remains 409 Conflict; its ProblemDetail reports the current version without exposing internal exception details.

The Day 30 evidence checklist and screenshots are located at:

```text
Daily_Tasks/day-30-validation-error-handling/evidence/
```

## Day 38 — JWT Ownership and IDOR Protection

The Task Service validates JWT signature, subject, expiry, JTI and `token_type=access`. Access tokens must be signed with the same `KANBAN_JWT_SECRET` configured in Auth Service and expire in exactly 300 seconds.

Task ownership is stored by authenticated username in `task.owner_username`. A new migration adds this column; existing rows receive `NULL`.

Ownership behavior:

- Normal users can list, read and modify tasks whose `owner_username` equals the JWT subject.
- Normal users cannot read or modify another user's private task.
- Other-project and other-user resources return 404 for reads or 403 for denied mutation according to existing Spring policy.
- ADMIN users can access tasks across owners according to the existing administrative policy.
- The assignee field is separate from task ownership and must not be used to infer ownership.
- Legacy rows with `NULL` owner usernames are not accessible to normal users; an approved migration/data-backfill strategy is required before treating them as owned.

The owner is derived from `SecurityContextHolder` and JWT subject, never from a request body or path-provided owner field. Ownership checks occur in `TaskService`, before reads and mutations.

Logout revocation is immediate across Auth and Task services. On logout, Auth stores the access-token JTI in `revoked_access_token`. Task Service sends the JTI to the Auth internal revocation endpoint using `KANBAN_REVOCATION_INTERNAL_KEY`; lookup failure or an unavailable internal service fails closed and rejects authentication.

## Day 36 - Sprint 3 Review and Swagger Demo

Sprint 3 delivered the implemented Task Service REST and documentation foundation:

- CRUD and project-scoped task retrieval
- Filtering and pagination
- Status and assignee workflow updates
- JPA/Flyway persistence
- Optimistic locking
- Validation and centralized ProblemDetail responses
- Swagger UI and OpenAPI
- Actuator health and information endpoints
- JUnit 5 and MockMvc coverage

Use `Daily_Tasks/day-36-sprint-3-review/README.md` for the five-minute demo sequence.

Project-level review, retrospective, and Sprint 4 backlog are in `Project/kanban-project/SPRINT-3-REVIEW.md`.

## Day 37 - Authentication and Authorization

Task Service validates JWT bearer tokens issued by Auth Service.

- Public: task health/info, Swagger/OpenAPI, and Actuator health.
- Protected: every `/api/v1` task operation requires authentication.
- USER: read and normal task mutations.
- ADMIN: read and normal task mutations plus task deletion.
- Missing authentication: HTTP 401 JSON ProblemDetail.
- Authenticated but insufficient role: HTTP 403 JSON ProblemDetail.

Configure the shared signing secret:

```powershell
$env:KANBAN_JWT_SECRET="the-same-random-secret-configured-in-auth-service"
$env:KANBAN_AUTH_REVOCATION_URL="http://localhost:8081"
$env:KANBAN_REVOCATION_INTERNAL_KEY="the-same-random-internal-key-configured-in-auth-service"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Example:

```powershell
$headers = @{ Authorization = "Bearer $token" }
Invoke-RestMethod -Headers $headers -Uri http://localhost:8083/api/v1/projects/101/tasks
Invoke-RestMethod -Method Delete -Headers $headers -Uri http://localhost:8083/api/v1/tasks/501
```

USER deletion returns 403; ADMIN deletion returns 204. Normal task DTO validation, optimistic locking, pagination, exception handling, and OpenAPI remain unchanged.

Method-level authorization is implemented with `@PreAuthorize`, for example `hasRole('ADMIN')` on task deletion. Security tests use H2 and `@WithMockUser`; they do not require live PostgreSQL.
