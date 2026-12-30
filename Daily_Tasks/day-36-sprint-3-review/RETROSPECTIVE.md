# Sprint 3 Retrospective

## What Went Well

- The Task Service has complete CRUD and workflow endpoint coverage.
- DTOs separate API contracts from JPA entities.
- Validation groups and custom patch validation cover full and partial updates.
- ProblemDetail responses provide consistent error information.
- Optimistic locking protects tasks from stale updates.
- Swagger/OpenAPI configuration includes status-specific media types and examples.
- JUnit 5, MockMvc, H2, and concurrent-update tests provide meaningful coverage.
- Separate task and auth responsibilities keep the two services independent.

## What Needs Improvement

- Auth REST controllers and Swagger documentation are not implemented.
- Auth application tests depend on database configuration rather than being fully isolated.
- Existing project documentation has proposed and implemented endpoints mixed together.
- The root project has no single Sprint 3 review document.
- The full live environment setup is not automated for both database-backed services.
- Evidence and demo checks should be recorded through a repeatable sequence.
- Sprint backlog items need explicit prioritization and acceptance criteria.

## Actionable Improvements

1. Add a real Auth REST controller only after its auth/session contract is finalized.
2. Add Swagger/OpenAPI dependencies and security documentation to Auth Service if that API is implemented.
3. Configure Auth tests to use H2 or test properties rather than local PostgreSQL.
4. Clearly label implemented and proposed endpoints in project documentation.
5. Add a root Kanban review document and keep sprint documents together.
6. Automate a demo setup check for Swagger UI and `/v3/api-docs`.
7. Add live smoke-test scripts that create, update, and delete a disposable task.
8. Assign owners and completion criteria to Sprint 4 backlog items.
