# Kanban Project — REST API Design

## 1. Project Overview

**Project Name:** Project & Task Management (Kanban)  
**Domain:** Productivity  
**Architecture:** Microservices  
**Services:** Auth Service and Task Service  
**API Style:** REST  
**Data Format:** JSON  
**Proposed API Version:** `/api/v1`

This document defines the REST API design for the Project & Task Management (Kanban) application.

It includes existing endpoints and proposed endpoints for managing users, projects, project members, tasks, subtasks, labels, sprints, comments, time logs and activities.

### Implementation Status

- Existing endpoints are documented based on the current source code.
- Proposed endpoints are API design specifications and are not claimed to be implemented.
- Auth Service currently contains user entity, repository and service-layer functionality, but no REST controller source was found.
- Task Service provides health, information, task CRUD, project/task retrieval, filtering, pagination, workflow updates and deletion endpoints.

---

## 2. REST API Design Conventions

| Rule | Convention |
|---|---|
| Resource naming | Use plural nouns |
| URL format | Lowercase and hyphen-separated |
| Request format | JSON |
| Response format | JSON |
| Create resource | POST |
| Retrieve resource | GET |
| Replace resource | PUT |
| Partially update resource | PATCH |
| Delete resource | DELETE |
| API versioning | `/api/v1` |
| Authentication | Bearer token for protected endpoints |
| Pagination | `page`, `size`, `sort` query parameters |

Use resource names instead of action names.

Correct: `GET /api/v1/tasks`

Incorrect: `GET /api/v1/getTasks`

---

## 3. Existing Implemented REST Endpoints

The following endpoints are confirmed in the current Task Service source code.

| Method | Endpoint | Purpose | Success |
|---|---|---|---|
| GET | `/api/tasks/health` | Check Task Service health | 200 |
| GET | `/api/tasks/info` | Retrieve application information | 200 |
| GET | `/actuator/health` | Spring Boot health information | 200 |
| GET | `/actuator/info` | Spring Boot application information | 200 |
| POST | `/api/v1/projects/{projectId}/tasks` | Create a task | 201 |
| GET | `/api/v1/projects/{projectId}/tasks` | List and filter/paginate project tasks | 200 |
| GET | `/api/v1/projects/{projectId}/tasks/{taskId}` | Retrieve a task within a project | 200 |
| GET | `/api/v1/tasks/{taskId}` | Retrieve a task | 200 |
| PUT | `/api/v1/tasks/{taskId}` | Replace a task | 200 |
| PATCH | `/api/v1/tasks/{taskId}` | Partially update a task | 200 |
| PATCH | `/api/v1/tasks/{taskId}/status` | Update task status | 200 |
| PATCH | `/api/v1/tasks/{taskId}/assignee` | Assign or unassign a task | 200 |
| DELETE | `/api/v1/tasks/{taskId}` | Delete a task | 204 |

Swagger UI: `http://localhost:8083/swagger-ui/index.html`

OpenAPI JSON: `http://localhost:8083/v3/api-docs`

**Sources:** `task-service/src/main/java/com/hcltraining/task/controller/TaskController.java` and `TaskResourceController.java`.

The Task Service response DTOs contain:

- `TaskServiceHealthResponse`: `serviceName`, `status`
- `TaskServiceInfoResponse`: `serviceName`, `activeProfile`

The Actuator endpoints are provided by Spring Boot configuration.

---

## 4. Proposed Authentication and User APIs

These endpoints are proposed based on the existing `AppUser`, `AppUserRepository` and `AppUserService` classes.

The current service layer supports user registration and activation. REST endpoints are not yet confirmed as implemented.

**Base URL:** `/api/v1`

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/users` | Register a user | `{"username":"arun","email":"arun@example.com","password":"example-password"}` | `{"id":1,"username":"arun","email":"arun@example.com","active":false}` | 201 Created |
| GET | `/api/v1/users` | List users | `?page=0&size=10` | `{"content":[{"id":1,"username":"arun","email":"arun@example.com","active":true}]}` | 200 OK |
| GET | `/api/v1/users/{userId}` | Get user details | No body | `{"id":1,"username":"arun","email":"arun@example.com","active":true}` | 200 OK |
| PATCH | `/api/v1/users/{userId}/activation` | Activate a user | `{"active":true}` | `{"id":1,"username":"arun","active":true}` | 200 OK |
| PATCH | `/api/v1/users/{userId}` | Update user details | `{"email":"new@example.com"}` | Updated user representation | 200 OK |
| DELETE | `/api/v1/users/{userId}` | Delete a user | No body | No response body | 204 No Content |
| POST | `/api/v1/auth/sessions` | Authenticate a user | `{"username":"arun","password":"example-password"}` | `{"accessToken":"<token>","tokenType":"Bearer"}` | 200 OK |
| DELETE | `/api/v1/auth/sessions/current` | End current session | No body | No response body | 204 No Content |

### User API Rules

1. Registration must reject duplicate usernames with `409 Conflict`.
2. Newly registered users are inactive according to the existing service logic.
3. Activating an already active user should return `409 Conflict`.
4. A missing user should return `404 Not Found`.
5. Passwords must never appear in API responses.
6. Passwords must be securely hashed before storage.
7. Login and session management are proposed functionality, not confirmed existing functionality.

---

## 5. Proposed Project APIs

Projects represent Kanban workspaces managed by Project Managers.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/projects` | Create a project | `{"name":"Website Redesign","description":"Redesign company website"}` | `{"id":101,"name":"Website Redesign","description":"Redesign company website"}` | 201 Created |
| GET | `/api/v1/projects` | List accessible projects | `?page=0&size=10` | `{"content":[{"id":101,"name":"Website Redesign"}]}` | 200 OK |
| GET | `/api/v1/projects/{projectId}` | Get project details | No body | Project details | 200 OK |
| PUT | `/api/v1/projects/{projectId}` | Replace project details | `{"name":"Website Revamp","description":"Updated scope"}` | Updated project | 200 OK |
| DELETE | `/api/v1/projects/{projectId}` | Delete a project | No body | No response body | 204 No Content |

---

## 6. Proposed Project Member APIs

These endpoints manage the relationship between users and projects.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/projects/{projectId}/members` | Add a project member | `{"userId":5,"role":"MEMBER"}` | `{"id":1,"projectId":101,"userId":5,"role":"MEMBER"}` | 201 Created |
| GET | `/api/v1/projects/{projectId}/members` | List project members | No body | Member list | 200 OK |
| GET | `/api/v1/projects/{projectId}/members/{userId}` | Get member details | No body | Member details | 200 OK |
| PATCH | `/api/v1/projects/{projectId}/members/{userId}` | Change member role | `{"role":"PROJECT_MANAGER"}` | Updated member | 200 OK |
| DELETE | `/api/v1/projects/{projectId}/members/{userId}` | Remove a member | No body | No response body | 204 No Content |

---

## 7. Proposed Task APIs

Tasks are the primary work items displayed on the Kanban board.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/projects/{projectId}/tasks` | Create a task | `{"title":"Design login page","description":"Create login UI","priority":"HIGH"}` | `{"id":501,"title":"Design login page","status":"TODO","priority":"HIGH"}` | 201 Created |
| GET | `/api/v1/projects/{projectId}/tasks` | List project tasks | `?status=TODO&page=0&size=10` | Task list | 200 OK |
| GET | `/api/v1/tasks/{taskId}` | Get task details | No body | Task details | 200 OK |
| PUT | `/api/v1/tasks/{taskId}` | Replace task details | Complete task representation | Updated task | 200 OK |
| PATCH | `/api/v1/tasks/{taskId}` | Partially update a task | `{"priority":"MEDIUM"}` | Updated task | 200 OK |
| PATCH | `/api/v1/tasks/{taskId}/status` | Move task across board columns | `{"status":"IN_PROGRESS"}` | `{"id":501,"status":"IN_PROGRESS"}` | 200 OK |
| PATCH | `/api/v1/tasks/{taskId}/assignee` | Assign a task | `{"assigneeId":5}` | `{"id":501,"assigneeId":5}` | 200 OK |
| DELETE | `/api/v1/tasks/{taskId}` | Delete a task | No body | No response body | 204 No Content |

Suggested task statuses:

- `TODO`
- `IN_PROGRESS`
- `IN_REVIEW`
- `DONE`

Suggested task priorities:

- `LOW`
- `MEDIUM`
- `HIGH`
- `URGENT`

Task updates should support optimistic locking to prevent accidental overwriting of concurrent changes.

---

## 8. Proposed Subtask APIs

Subtasks represent smaller work items within a task.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/tasks/{taskId}/subtasks` | Create a subtask | `{"title":"Create wireframe"}` | `{"id":701,"taskId":501,"title":"Create wireframe","completed":false}` | 201 Created |
| GET | `/api/v1/tasks/{taskId}/subtasks` | List subtasks | No body | Subtask list | 200 OK |
| GET | `/api/v1/subtasks/{subtaskId}` | Get subtask details | No body | Subtask details | 200 OK |
| PATCH | `/api/v1/subtasks/{subtaskId}` | Update subtask | `{"completed":true}` | Updated subtask | 200 OK |
| DELETE | `/api/v1/subtasks/{subtaskId}` | Delete a subtask | No body | No response body | 204 No Content |

---

## 9. Proposed Label APIs

Labels categorize tasks.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/projects/{projectId}/labels` | Create a label | `{"name":"Bug","color":"#FF0000"}` | `{"id":801,"name":"Bug","color":"#FF0000"}` | 201 Created |
| GET | `/api/v1/projects/{projectId}/labels` | List labels | No body | Label list | 200 OK |
| PUT | `/api/v1/labels/{labelId}` | Update a label | `{"name":"Defect","color":"#CC0000"}` | Updated label | 200 OK |
| DELETE | `/api/v1/labels/{labelId}` | Delete a label | No body | No response body | 204 No Content |
| PUT | `/api/v1/tasks/{taskId}/labels/{labelId}` | Assign a label to a task | No body | Updated association | 200 OK |
| DELETE | `/api/v1/tasks/{taskId}/labels/{labelId}` | Remove a task label | No body | No response body | 204 No Content |

---

## 10. Proposed Sprint APIs

Sprints organize project work into time periods.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/projects/{projectId}/sprints` | Create a sprint | `{"name":"Sprint 1","startDate":"2027-01-01","endDate":"2027-01-14"}` | `{"id":901,"name":"Sprint 1","status":"PLANNED"}` | 201 Created |
| GET | `/api/v1/projects/{projectId}/sprints` | List sprints | No body | Sprint list | 200 OK |
| GET | `/api/v1/sprints/{sprintId}` | Get sprint details | No body | Sprint details | 200 OK |
| PUT | `/api/v1/sprints/{sprintId}` | Update sprint | Sprint representation | Updated sprint | 200 OK |
| PATCH | `/api/v1/sprints/{sprintId}/status` | Change sprint status | `{"status":"ACTIVE"}` | `{"id":901,"status":"ACTIVE"}` | 200 OK |
| DELETE | `/api/v1/sprints/{sprintId}` | Delete a sprint | No body | No response body | 204 No Content |
| PUT | `/api/v1/sprints/{sprintId}/tasks/{taskId}` | Add task to sprint | No body | Updated association | 200 OK |
| DELETE | `/api/v1/sprints/{sprintId}/tasks/{taskId}` | Remove task from sprint | No body | No response body | 204 No Content |
| GET | `/api/v1/sprints/{sprintId}/burndown` | Get sprint burndown data | No body | `{"sprintId":901,"remainingWork":[{"date":"2027-01-01","count":10}]}` | 200 OK |

---

## 11. Proposed Comment APIs

Comments allow project members to discuss tasks.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/tasks/{taskId}/comments` | Add a comment | `{"content":"The design is ready for review."}` | `{"id":1001,"taskId":501,"content":"The design is ready for review."}` | 201 Created |
| GET | `/api/v1/tasks/{taskId}/comments` | List task comments | No body | Comment list | 200 OK |
| GET | `/api/v1/comments/{commentId}` | Get comment details | No body | Comment details | 200 OK |
| PATCH | `/api/v1/comments/{commentId}` | Edit a comment | `{"content":"Updated comment."}` | Updated comment | 200 OK |
| DELETE | `/api/v1/comments/{commentId}` | Delete a comment | No body | No response body | 204 No Content |

---

## 12. Proposed Time Log APIs

Time logs record time spent working on tasks.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| POST | `/api/v1/tasks/{taskId}/time-logs` | Record time spent | `{"minutes":60,"description":"Worked on UI design"}` | `{"id":1101,"taskId":501,"minutes":60}` | 201 Created |
| GET | `/api/v1/tasks/{taskId}/time-logs` | List task time logs | No body | Time log list | 200 OK |
| GET | `/api/v1/time-logs/{timeLogId}` | Get time log details | No body | Time log details | 200 OK |
| PATCH | `/api/v1/time-logs/{timeLogId}` | Update time log | `{"minutes":90}` | `{"id":1101,"minutes":90}` | 200 OK |
| DELETE | `/api/v1/time-logs/{timeLogId}` | Delete a time log | No body | No response body | 204 No Content |

---

## 13. Proposed Activity APIs

Activity records provide an audit trail of project and task changes.

| Method | Endpoint | Purpose | Request Example | Success Response | Status |
|---|---|---|---|---|---|
| GET | `/api/v1/projects/{projectId}/activities` | List project activity | `?page=0&size=20` | Activity list | 200 OK |
| GET | `/api/v1/activities/{activityId}` | Get activity details | No body | Activity details | 200 OK |

Activity records should normally be generated by the system when changes occur. Ordinary users should not freely edit these records.

---

## 14. Standard HTTP Status Codes

| Status Code | Meaning | Example |
|---|---|---|
| 200 OK | Request successful | GET, PUT, PATCH |
| 201 Created | Resource created successfully | POST |
| 204 No Content | Successful request without response body | DELETE |
| 400 Bad Request | Invalid request data | Missing required field |
| 401 Unauthorized | Authentication required or invalid | Missing token |
| 403 Forbidden | User lacks permission | Non-member accessing a private project |
| 404 Not Found | Resource does not exist | Unknown task ID |
| 409 Conflict | Conflict with current resource state | Duplicate username |
| 415 Unsupported Media Type | Unsupported content type | Invalid request format |
| 422 Unprocessable Content | Business validation failure | Invalid sprint date range |
| 500 Internal Server Error | Unexpected server error | Unhandled exception |
| 503 Service Unavailable | Service temporarily unavailable | Dependency unavailable |

---

## 15. Standard Error Response

Proposed common error response:

```json
{
  "timestamp": "2026-12-15T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Task not found",
  "path": "/api/v1/tasks/501"
}
```

Validation errors may include field-level details:

```json
{
  "timestamp": "2026-12-15T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "title": "Title is required"
  }
}
```

---

## 16. Security and Access Rules

1. Protected endpoints should require a valid bearer access token.
2. Only project members should access private project data.
3. Project Managers should manage project membership and sprints.
4. Members should perform task operations according to their permissions.
5. Passwords and password hashes must never appear in API responses.
6. Passwords must be stored using a secure password-hashing algorithm.
7. Validate request data before processing it.
8. Restrict access to resources belonging to other projects.
9. Record important changes in activity history.
10. Use HTTPS in deployed environments.

These are proposed API security requirements, not all confirmed as implemented.

---

## 17. REST Design Principles Applied

| Principle | Application |
|---|---|
| Resource-based URLs | `/projects`, `/tasks`, `/comments` |
| Correct HTTP methods | GET, POST, PUT, PATCH and DELETE |
| Statelessness | Requests carry the authentication context they need |
| Consistent naming | Plural resource names and predictable paths |
| Appropriate status codes | 201 for creation, 404 for missing resources |
| Idempotency | GET, PUT and DELETE operations are designed to be repeatable |
| Versioning | Proposed domain APIs use `/api/v1` |
| Separation of concerns | Auth Service handles users; Task Service handles task functionality |
| Consistent errors | Common JSON error structure |
| Security | Authentication and project membership authorization |

---

## 18. Implementation Status Checklist

| Component | Status |
|---|---|
| AppUser entity | Implemented |
| BaseEntity with generated ID | Implemented |
| AppUserRepository | Implemented |
| User registration service logic | Implemented |
| User activation service logic | Implemented |
| Auth REST controller | Not found in source tree |
| Task Service controller | Implemented |
| Task Service health endpoint | Implemented |
| Task Service info endpoint | Implemented |
| Task CRUD API | Implemented |
| Project APIs | Proposed |
| Project Member APIs | Proposed |
| Subtask APIs | Proposed |
| Label APIs | Proposed |
| Sprint APIs | Proposed |
| Comment APIs | Proposed |
| Time Log APIs | Proposed |
| Activity APIs | Proposed |
| Authentication and authorization APIs | Proposed |

---

## 19. Verification Checklist

- [x] REST resource names use nouns.
- [x] Existing Task Service endpoints are identified separately.
- [x] Proposed endpoints use consistent `/api/v1` versioning.
- [x] HTTP methods match intended operations.
- [x] Request and response examples are provided.
- [x] Success and error status codes are documented.
- [x] Passwords are excluded from response examples.
- [x] Authentication and authorization requirements are documented.
- [x] All 10 core project entities are covered.
- [x] Implemented functionality is distinguished from proposed functionality.

---

## 20. Conclusion

This API design provides a consistent REST interface for the Project & Task Management (Kanban) application.

It covers authentication, users, projects, project members, tasks, subtasks, labels, sprints, comments, time logs and activities.

The design follows REST resource naming conventions, appropriate HTTP methods, standard status codes, API versioning and security principles.

This document is an API design deliverable. Proposed endpoints must be implemented and tested before they can be considered working application features.