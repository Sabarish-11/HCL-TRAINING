# AI Usage Log — Day 32

## Purpose

This log records AI assistance and verification for both Day 32 Spring Data JPA tracks: the copied Books API using MySQL and the Kanban Task Service using PostgreSQL.

## Books API JPA implementation

- **AI-assisted work:** Reviewed the copied Books API structure and requirements; helped design the author/book mappings, repositories, derived query, JPQL query, native query, MySQL migration, and environment-based configuration; then assisted with the repository-backed service and persistence tests.
- **Review checks:** Compared entity columns with the Flyway SQL, checked that author IDs and author routes remain stable, confirmed book deletion leaves author rows, and reviewed transaction boundaries and existing API behavior.
- **Testing work:** Added tests for repository queries, author retention, reading committed data in a separate transaction, and rollback of author registration when book insertion fails. The test configuration uses test-scoped H2 and disables Flyway; it does not connect to `books_db`.

## Kanban Task Service JPA implementation

- **AI-assisted work:** Reviewed existing API behavior and tests; implemented the approved task-only entity, repository, PostgreSQL configuration, Flyway migration, persistence service, and documentation.
- **Review checks:** Preserved Task Service routes, filtering, pagination, task ID sequence start, enum values, optimistic version checking, and HTTP 409 conflicts. Project and assignee IDs remain scalar values. Auth Service and `kanban_db` were not modified.
- **Testing work:** Added repository persistence/filter/paging coverage and same-value PUT/PATCH version-increment tests. Tests use test-scoped H2 with Flyway disabled.

## Human review and actual verification

AI-generated suggestions were treated as drafts and reviewed against each project’s code and API contract. Books API verification used MySQL database `books_db`, successfully applied Flyway, verified book creation and retrieval, and confirmed retrieval after an application restart. Its Maven result was 13 tests passed, 0 failures, 0 errors, and 0 skipped.

Kanban Task Service verification used the separate PostgreSQL database `kanban_task_db`, applied its Flyway migration, and verified task API behavior and database persistence after an application restart. Its Maven result was 19 tests passed, 0 failures, 0 errors, and 0 skipped. The Auth Service and `kanban_db` were not modified.

No database credentials are recorded here. The central `evidence/` folder contains these 12 verified screenshots:

1. `01-project-structure.png`
2. `02-mysql-database-created.png`
3. `03-books-mysql-migration-success.png`
4. `04-books-mysql-records.png`
5. `05-books-api-tests-passed.png`
6. `06-task-service-postgresql-started.png`
7. `07-kanban-swagger-create-task.png`
8. `08-kanban-get-tasks.png`
9. `09-kanban-put-version-increment.png`
10. `10-kanban-stale-version-conflict.png`
11. `11-kanban-patch-version-increment.png`
12. `12-kanban-postgres-record.png`

No separate screenshot showing either application restart was captured; restart persistence was verified separately.

## Day 32 deliverables and completion

- Both Books API and Kanban Task Service JPA tracks are implemented and their test suites passed with the recorded results above.
- Both real database persistence checks across application restart were completed.
- All 12 available screenshots are in the shared Day 32 evidence folder; the restart steps have no dedicated screenshot.
- Auth Service was not modified.

## Key lesson

JPA mappings, migrations, and repository queries need to agree with each other. Code review and test compilation can catch source-level problems, while database validation and restart checks must be performed against the intended database before claiming persistence.
