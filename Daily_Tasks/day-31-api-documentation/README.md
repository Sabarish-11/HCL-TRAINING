# Day 31 — API Documentation

## Scope

This deliverable documents the Day 30 Books API continuation and every Task Service controller route, plus the Kanban Actuator health and info routes. The Books API is a separate Day 31 copy; files under `day-30-validation-error-handling/` are preserved. The Kanban service keeps its existing behavior, validation, and ProblemDetail responses.

The applications use Spring Boot 4.1.x, Java 21, and `springdoc-openapi-starter-webmvc-ui` 3.2.1. This is a code-first OpenAPI 3 workflow: controller annotations and DTO metadata produce the runtime contract, then the generated documents are exported for distribution. Contract-first would define and review the OpenAPI document before implementation and use it to guide or generate server/client code.

## Run and view Swagger UI

Run each command from its application folder in PowerShell:

```powershell
cd Daily_Tasks/day-31-api-documentation/books-api
./mvnw.cmd spring-boot:run
```

Books Swagger UI: <http://localhost:8080/swagger-ui/index.html>

Books generated document: <http://localhost:8080/v3/api-docs>

```powershell
cd Project/kanban-project/task-service
./mvnw.cmd spring-boot:run
```

Kanban Swagger UI: <http://localhost:8083/swagger-ui/index.html>

Kanban generated document: <http://localhost:8083/v3/api-docs>

The applications need separate terminals. Kanban Actuator health and info are also documented at `/actuator/health` and `/actuator/info`.

## OpenAPI exports and validation

- Books export: `books-api/openapi.json`
- Kanban export: `kanban/openapi.json`

Each export is captured from the corresponding running `/v3/api-docs` endpoint. Validate both as OpenAPI 3 documents with a compatible CLI, for example `npx @redocly/cli lint <spec-file>` when that CLI is installed. A successful HTTP response alone is not a schema validation; record the validator and result during implementation verification.

## Documented behavior

- Books CRUD, title search, author listing, and nested author books; request/response schemas, JSON/XML support, examples, validation errors, malformed JSON, and existing empty-body 404 responses.
- Kanban health/info, task CRUD, nested project resources, list filtering and paging, general PATCH, status PATCH, assignee PATCH, delete, and Actuator health/info; success schemas/examples and applicable 400, 404, 409, and 500 ProblemDetail errors.
- Validation ProblemDetail includes the service's `fieldErrors` extension. Task version conflicts remain 409. No endpoint behavior is changed for documentation.

## Evidence capture sequence

Save genuine application screenshots under `evidence/`; do not create substitutes or screenshots of mockups.

1. Books Swagger UI overview: `evidence/01-books-swagger-ui.png`
2. Books endpoint list: `evidence/02-books-all-endpoints.png`
3. Books request and response examples: `evidence/03-books-request-response-examples.png`
4. Books OpenAPI JSON (`/v3/api-docs`): `evidence/04-books-openapi-json.png`
5. Kanban Swagger UI overview: `evidence/05-kanban-swagger-ui.png`
6. Kanban task and Actuator endpoint list: `evidence/06-kanban-all-endpoints.png`
7. Kanban request, response, and error examples: `evidence/07-kanban-request-response-errors.png`
8. Kanban OpenAPI JSON (`/v3/api-docs`): `evidence/08-kanban-openapi-json.png`

The corresponding standalone JSON exports are the primary machine-readable deliverables; screenshots provide visual evidence of the running UI and document endpoint.
