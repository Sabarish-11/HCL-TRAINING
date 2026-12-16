# Day 30 — Validation and Error Handling

## 1. Overview

Day 30 adds request validation and consistent error handling to both the Books API from Day 29 and the Kanban Task Service. Bean Validation rejects invalid request data at the HTTP boundary. Custom constraints cover ISBN checksums and the Kanban PATCH update invariant. Validation failures use Spring `ProblemDetail` with field-level messages.

The Books API retains JSON/XML content negotiation and partial PATCH behavior. The Kanban service retains its task workflow, optional PATCH fields, in-memory storage, and optimistic version checks.

## 2. Technologies

| Component | Version / purpose |
|---|---|
| Java | 21 |
| Books API Spring Boot | 4.1.3 |
| Kanban Task Service Spring Boot | 4.1.1 |
| Jakarta Bean Validation | Boot-managed `spring-boot-starter-validation` |
| Spring Web MVC | REST endpoints and ProblemDetail responses |
| JUnit 5 / MockMvc | Automated controller and validator tests |
| Postman | Manual API verification |

No validation dependency version override is used.

## 3. Books API

Location: `Daily_Tasks/day-30-validation-error-handling/books-api/`

### Validation rules

`BookRequest` validates POST and PUT bodies:

- `title`: required, non-blank, maximum 200 characters.
- `author`: required, non-blank, maximum 120 characters.
- `isbn`: required and valid according to `@ValidIsbn`.
- `price`: positive.

`@ValidIsbn` is implemented by `IsbnValidator`. It accepts ISBN-10 and ISBN-13, allowing spaces and hyphens. It checks the ISBN-10 weighted modulo-11 checksum (including `X` as the final check character) and the ISBN-13 alternating 1/3 weighted modulo-10 checksum. Null and blank values are left to the separate required-field constraint; malformed and incorrect-checksum values are rejected.

`BookPatchRequest` keeps all properties optional. Constraints reject invalid values when supplied, while omitted null fields remain valid and unchanged by the service. A supplied blank string is rejected. A supplied price must remain positive.

### Content negotiation and endpoints

The API runs on port **8080**. Existing JSON and XML response support remains available using the `Accept` header. Write mappings also allow `application/problem+json`, so invalid requests with that Accept value reach the validation handler instead of failing mapping with 406. A successful JSON create still returns `201 Created` with a JSON book response.

| Method | Endpoint | Behavior |
|---|---|---|
| POST | `/api/books` | Create a validated book |
| GET | `/api/books` | List books; supports JSON/XML and optional title search |
| GET | `/api/books/{id}` | Retrieve a book; missing book returns 404 |
| PUT | `/api/books/{id}` | Replace a book using a complete validated request |
| PATCH | `/api/books/{id}` | Update only supplied valid fields |
| DELETE | `/api/books/{id}` | Delete a book |
| GET | `/api/authors` | List authors |
| GET | `/api/authors/{authorId}/books` | List books for an author |

Storage remains in-memory, as in Day 29.

## 4. Kanban Task Service

Location: `Project/kanban-project/task-service/`

The default application port is **8083**, matching the Postman collection. The `dev` profile also uses 8083 and the `prod` profile uses 8084.

### Request DTO validation

- `TaskRequest`: title is required and non-blank (maximum 160 characters); description is optional (maximum 2000 characters); priority is required.
- `TaskUpdateRequest` for PUT: title, description, status, and priority are required; version is required and must be zero or greater.
- `TaskUpdateRequest` for PATCH: editable properties remain optional; supplied title cannot be blank; version is still required and non-negative.
- `TaskStatusUpdateRequest`: status and version are required; version must be non-negative.
- `TaskAssigneeUpdateRequest`: version is required and non-negative; a supplied assignee ID must be positive. Null assignee remains supported to unassign a task.

PUT-required fields use the `FullReplacement` validation group. PATCH uses the `PartialUpdate` group alongside the default field constraints, preserving partial-update semantics.

### Custom PATCH business rule

`@ValidTaskPatch` / `TaskPatchValidator` implement a class-level constraint for the general task PATCH endpoint. A PATCH must contain at least one editable property: `title`, `description`, `status`, or `priority`. The version token alone is not an update. This is the same invariant already enforced in `TaskService`; validation moves the feedback to the request boundary without adding a new domain restriction. Dedicated status and assignee PATCH endpoints keep their own request rules.

### Existing task behavior

The service continues to support task creation, nested project-task routes, retrieval, full PUT replacement, partial PATCH, status/assignee updates, deletion, pagination, and in-memory storage. Successful changes increment the version. A stale expected version continues to return 409.

## 5. ProblemDetail and HTTP status handling

Both applications use Spring `ProblemDetail` for validation errors. Validation responses include:

- `type` (set to `about:blank`)
- `title`
- `status`
- `detail`
- `instance`
- `fieldErrors`: an array of `{ "field", "message" }` entries

Example validation response:

```json
{
  "type": "about:blank",
  "title": "Request validation failed",
  "status": 400,
  "detail": "One or more request fields are invalid.",
  "instance": "/api/books",
  "fieldErrors": [
    { "field": "title", "message": "Title is required" }
  ]
}
```

The Kanban advice maps service `ResponseStatusException` statuses into ProblemDetail while preserving their status codes. It uses generic details for unexpected 500 errors and does not expose stack traces or internal exception text.

| Status | Meaning |
|---|---|
| 400 Bad Request | Invalid body or request value |
| 404 Not Found | Requested task or nested task resource is missing |
| 409 Conflict | Supplied task version is stale |
| 500 Internal Server Error | Unexpected server error with a generic detail |

Books missing-resource routes retain their existing 404 status (those controller paths return an empty body). Kanban not-found and version-conflict responses are ProblemDetail.

Example Kanban 404:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Task not found: 999999",
  "instance": "/api/v1/tasks/999999"
}
```

Example Kanban 409:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Task version conflict. Current version: 1",
  "instance": "/api/v1/tasks/501"
}
```

## 6. Run the applications

Run each command from its project directory in PowerShell.

Books API:

```powershell
.\mvnw.cmd spring-boot:run
```

Base URL: `http://localhost:8080`

Kanban Task Service:

```powershell
.\mvnw.cmd spring-boot:run
```

Base URL: `http://localhost:8083`

Both services use in-memory storage and reset their data when restarted.

## 7. Automated tests

Run from each application directory:

```powershell
.\mvnw.cmd test -q
```

Books API test coverage includes valid creation, blank and invalid fields, price validation, ISBN-10/13 checksums, ProblemDetail negotiation using `Accept: application/problem+json`, PATCH validation and omission behavior, missing-book 404, and XML output.

Kanban coverage includes invalid create and full replacement requests, invalid PATCH values, the custom no-empty-PATCH rule, valid partial PATCH with omitted values preserved, missing-task 404, stale-version 409, and existing workflow/profile tests.

Final test results:

| Project | Tests | Failures | Errors | Skipped | Result |
|---|---:|---:|---:|---:|---|
| Books API | 9 | 0 | 0 | 0 | Passed |
| Kanban Task Service | 16 | 0 | 0 | 0 | Passed |

The requested `mvnw.cmd test -q` commands were attempted for both projects. In this PowerShell environment, the wrapper bootstrap stopped with `Cannot index into a null array` before Maven started. Both suites were then run successfully with the installed Maven command, `mvn.cmd test -q`. No wrapper files were changed.

## 8. Postman collections

- Books: `Daily_Tasks/day-30-validation-error-handling/books-api/Day 30 - Books API.postman_collection.json`
- Kanban: `Project/kanban-project/task-service/Task Service - Day 29.postman_collection.json` (collection title updated for Day 30; the existing collection is extended in place)

The Kanban collection uses `baseUrl` `http://localhost:8083`. Run its valid create/update setup requests before requests that use the collection `taskId` and `version` variables.

## 9. Evidence screenshots

All 13 listed screenshots were present during final documentation review. The exact names are recorded in [`evidence/screenshot-checklist.md`](evidence/screenshot-checklist.md). The two Books PATCH captures are named `05-patch-validation-and-partial-update-invalid.png` and `06-patch-validation-and-partial-update-valid.png`.

## 10. Key implementation notes

- Validation uses Jakarta annotations and Boot-managed validation dependencies.
- `@ValidIsbn` validates actual ISBN checksums rather than only string shape.
- Kanban PUT and PATCH share a DTO while validation groups distinguish replacement requirements from optional patch fields.
- The custom Kanban rule formalizes the service's existing requirement that a general PATCH contains at least one editable field.
- ProblemDetail preserves the intended HTTP meaning of invalid input, missing resources, stale versions, and unexpected errors.
