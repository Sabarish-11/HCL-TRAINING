# AI Usage Log — Day 33

## Implementation and verification

- **Books API design assistance:** Reviewed the current entity and schema mappings, then implemented the writable `BookEntity.author` relationship, inverse author collection with PERSIST/MERGE cascade only, inventory/version fields, an additive V2 migration, safe paginated sorting, an author fetch join with count query, and transactional borrow plus ledger persistence.
- **Books API test assistance:** Added persistence, relationship, pagination, borrowing, rollback, and optimistic-lock test coverage. Automated tests use test-only H2 with Flyway disabled; rollback and optimistic locking were verified by those H2 tests, not against live MySQL.
- **Task Service test assistance:** Added a simultaneous two-request update test using the same expected version. The H2 test checks one 200, one 409, and final persisted version 1. Project and assignee remain scalar cross-service IDs.
- **Migration review:** V1 was not edited. V2 adds inventory/version columns with defaults and a separate borrowing table with a book foreign key. On live MySQL, Flyway validated both migrations and confirmed schema version 2.
- **Automated test results:** Books API 24 tests passed, 0 failures, 0 errors, 0 skipped; Task Service 20 tests passed, 0 failures, 0 errors, 0 skipped. Both suites use isolated H2.
- **Live Books API verification:** The API started on port 8081 and connected to MySQL 8.0.41. `GET /api/books`, paginated/sorted books, `GET /api/authors`, `GET /api/authors/1/books`, and `POST /api/books/1/borrow` succeeded. Live API requests on `localhost:8081` returned HTTP 409 for borrowing with no available copies and deleting a borrowed book. MySQL directly showed `available_copies = 4`, `version = 1`, and one borrowing-history record for book 1.
- **Verification boundaries:** Transaction rollback and optimistic locking were verified through H2 automated tests, not live MySQL. Task Service concurrency was verified through H2 tests, not live PostgreSQL.
- **Evidence:** Eleven Day 33 screenshots are present in `Daily_Tasks/day-33-spring-data-jpa/evidence/`; Day 32 screenshots remain separate.
