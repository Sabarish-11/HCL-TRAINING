# Day 32 — Spring Data JPA, Part 1

## Scope

Day 32 has two implementation tracks. The daily training track uses a separate copy of the Day 31 Books API at `books-api/`; Day 31 remains unchanged. The Kanban Task Service is maintained in `Project/kanban-project/task-service/` and uses its own PostgreSQL database.

## Learning objectives

- Map Java entities to database tables and columns with JPA.
- Use generated IDs, entity relationships, and `JpaRepository`.
- Write derived queries, JPQL queries, and native SQL queries.
- Use Flyway migrations for schema creation and Hibernate validation for schema checks.
- Verify that records remain available after an application restart.

## Books API implementation

The API uses `AuthorEntity` and `BookEntity` for persistence. The existing `Book` record and request/response DTOs remain the API-facing model, so database entities are mapped into the existing response format.

`AuthorEntity` maps to `authors` with an auto-generated `author_id` and a unique author name. `BookEntity` maps to `books` with an auto-generated `book_id`, title, author name, `author_id`, ISBN, and price. The author ID is a foreign key to `authors.author_id`. The author name is also stored on a book so the required string-based derived query can search it directly. Author rows are retained when their last book is deleted, preserving the author registry and author IDs.

`AuthorRepository` and `BookRepository` extend `JpaRepository`. The book repository provides:

- `findByTitleContainingIgnoreCase` for the existing title search.
- `findByAuthorContainingIgnoreCase` for case-insensitive partial author matching.
- `searchTitleOrIsbn`, a JPQL query matching a title substring or ISBN.
- `findAtOrAbovePrice`, a native SQL query ordered by book ID.

Book creation registers or reuses the author and saves the book in one transaction. A failed book insert rolls back the new author registration. Deleting a book leaves the author record in place.

## Flyway migration and schema validation

`books-api/src/main/resources/db/migration/V1__create_authors_and_books.sql` creates the `authors` and `books` tables, their generated primary keys, the unique author name, the author foreign key, and an author ID index. The ISBN column is MySQL `TEXT`; `BookEntity.isbn` uses Hibernate JDBC `LONGVARCHAR` with a `TEXT` column definition.

Flyway owns schema creation. Hibernate is configured with `spring.jpa.hibernate.ddl-auto=validate`, so it checks entity mappings against the migrated schema without updating tables. Basic SQL initialization is disabled.

## MySQL setup

The API targets the local MySQL database `books_db`. Set these variables in the PowerShell terminal used to launch Maven:

```powershell
$env:BOOKS_DB_URL = 'jdbc:mysql://localhost:3306/books_db'
$env:BOOKS_DB_USERNAME = Read-Host 'MySQL username'
$securePassword = Read-Host 'MySQL password' -AsSecureString
$env:BOOKS_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $securePassword).Password
```

The URL defaults to `jdbc:mysql://localhost:3306/books_db`; the username and password are required environment variables. Do not put credentials in project files or commit them. Closing the terminal clears these process-scoped variables.

From `books-api/`, run:

```powershell
mvn.cmd spring-boot:run
```

On startup, Flyway applies pending versioned migrations and Hibernate validates the resulting schema. The recorded local verification used database `books_db` and reports the V1 migration applied successfully.

## API endpoints

Base path: `/api`. Book responses retain the existing fields `id`, `title`, `author`, `isbn`, and `price`; JSON and XML response negotiation remains supported where previously available.

| Method | Endpoint | Behavior |
|---|---|---|
| POST | `/api/books` | Create a book; returns `201 Created` and a `Location` header |
| GET | `/api/books` | List books |
| GET | `/api/books?title=Effective` | Case-insensitive partial title search |
| GET | `/api/books/{id}` | Retrieve one book |
| PUT | `/api/books/{id}` | Replace a book |
| PATCH | `/api/books/{id}` | Partially update supplied fields |
| DELETE | `/api/books/{id}` | Delete a book and retain its author record |
| GET | `/api/authors` | List registered authors in ID order |
| GET | `/api/authors/{authorId}/books` | List books for an author; returns 404 when none exist |

Create a book:

```http
POST /api/books
Content-Type: application/json

{
  "title": "Effective Java",
  "author": "Joshua Bloch",
  "isbn": "9780134685991",
  "price": 45.00
}
```

Search by title and retrieve authors:

```http
GET /api/books?title=effective
GET /api/authors
GET /api/authors/1/books
```

Existing ISBN validation, request validation, ProblemDetail responses, missing-resource responses, and partial-update behavior are retained.

## Tests and actual verification

Run the Books API test suite from `books-api/`:

```powershell
mvn.cmd test -q
```

Recorded results: **13 tests passed, 0 failures, 0 errors, 0 skipped**. The suite runs against test-scoped H2 with Flyway disabled, so it does not connect to or modify `books_db`. It includes controller/validation tests, ISBN validator tests, repository query checks, a committed-write/read in separate transactions, and author retention/rollback checks.

The local database verification recorded for this implementation states:

- MySQL database: `books_db`.
- Flyway V1 migration executed successfully.
- Book creation and retrieval succeeded through the API.
- A created book remained retrievable after stopping and restarting the application.

## Kanban Task Service (PostgreSQL)

The Task Service replaces its in-memory map with `TaskEntity` and `TaskRepository`, a Flyway-managed PostgreSQL task table, and Hibernate schema validation. It targets the separate `kanban_task_db` database. Project and assignee identifiers remain values without Auth Service foreign keys. The API retains its routes, status and priority values, project filtering, pagination and ascending task ID order (maximum page size 100). JPA `@Version` and an expected-version compare-and-increment preserve optimistic conflict handling, including HTTP 409 responses and incremented versions for same-value updates.

Recorded Task Service test results: **19 tests passed, 0 failures, 0 errors, 0 skipped**. Tests use isolated H2 with Flyway disabled. Separately, PostgreSQL migration, API CRUD/version behavior, and task row persistence were verified against `kanban_task_db`. Task data was verified after an application restart.

The Auth Service and its `kanban_db` database were not modified.

## Evidence

All 12 verified Day 32 screenshots are stored centrally in `evidence/` for both tracks. No separate screenshot showing either application restart was captured; restart persistence was verified separately.

| # | Screenshot | Milestone |
|---:|---|---|
| 01 | `01-project-structure.png` | Day 32 project structure |
| 02 | `02-mysql-database-created.png` | MySQL `books_db` |
| 03 | `03-books-mysql-migration-success.png` | Books schema/Flyway tables |
| 04 | `04-books-mysql-records.png` | Books MySQL records |
| 05 | `05-books-api-tests-passed.png` | Books API test result |
| 06 | `06-task-service-postgresql-started.png` | Task Service PostgreSQL startup and migration |
| 07 | `07-kanban-swagger-create-task.png` | Task creation response |
| 08 | `08-kanban-get-tasks.png` | Task retrieval response |
| 09 | `09-kanban-put-version-increment.png` | PUT version increment |
| 10 | `10-kanban-stale-version-conflict.png` | Stale-version HTTP 409 |
| 11 | `11-kanban-patch-version-increment.png` | PATCH status/version update |
| 12 | `12-kanban-postgres-record.png` | Persisted PostgreSQL task row |

## Day 32 completion criteria

| Deliverable | Result |
|---|---|
| Books API JPA entities, repositories, queries, MySQL migration, and validation | Complete |
| Books API author ID/API compatibility and transactional persistence | Complete |
| Books API tests | 13 passed, 0 failures, 0 errors |
| Task Service JPA entity/repository, PostgreSQL migration, and validation | Complete |
| Task Service API compatibility, pagination, and optimistic locking | Complete |
| Task Service tests | 19 passed, 0 failures, 0 errors |
| Real database persistence after restart for both services | Verified separately |
| Shared central Day 32 evidence folder | 12 screenshots present; no separate restart screenshot |
| Auth Service and `kanban_db` untouched | Confirmed for project files; no Auth changes made |

## Day 32 baseline

Before implementation, the Day 31 Books API baseline had 5 passing tests and the Task Service baseline had 16 passing tests. The Day 32 Books API copy also passed its 5-test baseline before JPA changes.

| Application | Tests | Failures | Errors | Skipped | Result |
|---|---:|---:|---:|---:|---|
| Day 31 Books API source | 5 | 0 | 0 | 0 | PASS |
| Day 32 Books API copy before JPA | 5 | 0 | 0 | 0 | PASS |
| Kanban Task Service before JPA | 16 | 0 | 0 | 0 | PASS |
