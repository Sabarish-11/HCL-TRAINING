# Day 36 — Sprint 3 Review: Swagger Demo

## 1. Objective

Complete the Sprint 3 review and prepare a clear five-minute Swagger demonstration for the Kanban project.

The demo uses only implemented behavior:

- Auth Service: domain, repository, security, and JWT service work.
- Task Service: health, information, task CRUD, workflow updates, pagination, validation, optimistic locking, and OpenAPI/Swagger.

## 2. Sprint 3 Review Scope

Sprint 3 work reviewed in this repository:

1. REST API design and controller implementation.
2. Validation and centralized ProblemDetail error handling.
3. JPA persistence and database migration.
4. Concurrent update handling and optimistic locking.
5. Swagger/OpenAPI configuration and examples.
6. Automated tests and Actuator health information.

## 3. Project and Service Ports

| Service | Default port | Swagger UI | OpenAPI JSON | Health |
|---|---:|---|---|---|
| Auth Service | 8080 | Not configured in source | Not configured in source | No Actuator dependency/source endpoint found |
| Task Service | 8083 | `http://localhost:8083/swagger-ui/index.html` | `http://localhost:8083/v3/api-docs` | `/api/tasks/health`, `/actuator/health` |
| Task Service production profile | 8084 | `http://localhost:8084/swagger-ui/index.html` | `http://localhost:8084/v3/api-docs` | `/actuator/health` |

The Auth Service is not Swagger-ready in its current source. Do not demonstrate proposed authentication endpoints as working REST APIs.

## 4. Implemented Task API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/tasks/health` | Task Service health DTO |
| GET | `/api/tasks/info` | Task Service information DTO |
| GET | `/actuator/health` | Spring Boot health |
| GET | `/actuator/info` | Spring Boot application information |
| POST | `/api/v1/projects/{projectId}/tasks` | Create a task |
| GET | `/api/v1/projects/{projectId}/tasks` | Paginate/filter project tasks |
| GET | `/api/v1/projects/{projectId}/tasks/{taskId}` | Get a task within a project |
| GET | `/api/v1/tasks/{taskId}` | Get a task |
| PUT | `/api/v1/tasks/{taskId}` | Replace a task |
| PATCH | `/api/v1/tasks/{taskId}` | Partially update a task |
| PATCH | `/api/v1/tasks/{taskId}/status` | Update status |
| PATCH | `/api/v1/tasks/{taskId}/assignee` | Assign or unassign |
| DELETE | `/api/v1/tasks/{taskId}` | Delete a task |

## 5. Five-Minute Swagger Demo Sequence

### 0:00-0:45 — Introduce the project

- Explain that the Kanban project contains an Auth Service and a Task Service.
- State that this demo focuses on the implemented Task Service.
- Note that the Auth Service has no REST controller or Swagger configuration in the current source tree.

### 0:45-1:15 — Open Swagger UI

- Start the Task Service on port 8083 with a configured PostgreSQL database.
- Open `http://localhost:8083/swagger-ui/index.html`.
- Open `http://localhost:8083/v3/api-docs` and explain that Swagger UI renders this OpenAPI document.

### 1:15-2:45 — Demonstrate important endpoints

1. Execute `GET /api/tasks/health`.
2. Execute `POST /api/v1/projects/101/tasks` with:

```json
{
  "title": "Design login page",
  "description": "Create login UI",
  "priority": "HIGH"
}
```

3. Record the returned `id`, confirm `201`, `Location`, version `0`, and status `TODO`.
4. Execute `GET /api/v1/projects/101/tasks?status=TODO&page=0&size=10`.
5. Demonstrate `PATCH /api/v1/tasks/{taskId}/status` using the actual current version:

```json
{
  "status": "IN_REVIEW",
  "version": 0
}
```

### 2:45-3:45 — Show validation and error handling

- Send a create request with a blank title.
- Show HTTP 400 with `application/problem+json`.
- Point out the `fieldErrors` array.
- Call an unknown task ID or an ID with the wrong project to show HTTP 404.
- Optionally demonstrate a stale version with HTTP 409.

### 3:45-4:30 — Explain architecture and decisions

- Controller, service, repository, entity, model, DTO, validation, and exception layers.
- Request and response DTOs prevent entity exposure.
- JPA and Flyway own task persistence.
- `@Version` provides optimistic locking.
- Validation groups distinguish PUT and PATCH requirements.
- Actuator exposes health and info.

### 4:30-5:00 — Close with Sprint 3 value and limits

- Summarize CRUD, filtering, updates, validation, persistence, and Swagger.
- Clearly separate implemented Auth Service work from proposed Auth REST APIs.
- Mention the next Sprint priorities without presenting them as implemented.

## 6. Request and Response Examples

Create response:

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

Validation response:

```json
{
  "type": "about:blank",
  "title": "Request validation failed",
  "status": 400,
  "detail": "One or more request fields are invalid.",
  "instance": "/api/v1/projects/101/tasks",
  "fieldErrors": [
    {
      "field": "title",
      "message": "Task title is required"
    }
  ]
}
```

## 7. Verification Commands

Task tests:

```powershell
cd Project\kanban-project\task-service
.\mvnw.cmd test
```

Auth tests:

```powershell
cd Project\kanban-project\auth-service
.\mvnw.cmd test
```

Open Task Swagger:

```text
http://localhost:8083/swagger-ui/index.html
```

Open Task OpenAPI JSON:

```text
http://localhost:8083/v3/api-docs
```
