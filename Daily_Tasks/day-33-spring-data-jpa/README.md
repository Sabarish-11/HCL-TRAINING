# Day 33 — Spring Data JPA, Part 2

## Books API relationships and inventory

`BookEntity.author` is the writable owning side (`@ManyToOne(fetch = LAZY)`) and stores `books.author_id`. `AuthorEntity.books` is the inverse `@OneToMany(mappedBy = "author")` side. Helpers keep both Java references synchronized. The author collection cascades only PERSIST and MERGE; it does not cascade REMOVE and has no orphan removal, so deleting a book retains its author. The old `books.author` display column remains mapped separately to keep responses and case-insensitive author search compatible.

Books start with five available copies. Flyway V2 adds `available_copies` and `version` with database defaults (5 and 0) so existing rows are backfilled without losing data. `BookEntity.version` uses `@Version`; PUT/PATCH updates do not change inventory. The borrowing ledger stores successful borrow events. `POST /api/books/{id}/borrow` updates inventory and inserts a ledger row in one transaction. No-copy and stale-inventory conditions are handled as conflicts by the API. The live no-copy and borrowed-book deletion checks returned HTTP 409; optimistic-lock conflicts have not been verified against live MySQL.

## Books paging and fetch behavior

The existing `GET /api/books` contract remains a list. `GET /api/books/page?page=0&size=10&sort=title&direction=asc` adds a `Page` response with `Pageable` input. Page is zero-based; size is 1–100; sort accepts only `id`, `title`, `author`, or `price`. The paginated repository query fetch-joins the to-one author and uses a separate count query for title-filtered pages. It does not fetch-join the author collection. Other entity reads retain lazy author loading. Query-statistics tests bound page loading to the fetch-joined content query and count query, preventing author N+1 selects.

## Task Service concurrency verification

The Task Service continues to store `projectId` and `assignedTo` as scalar IDs because those values belong to other services. Its existing pagination, sorting, transactions, and `@Version` checks remain. A new simultaneous MockMvc test sends two updates with expected version 0 through separate request threads/transactions; it verifies one HTTP 200, one HTTP 409, and a final database version of 1.

## Automated H2 test results

Run both suites from their project directories with `mvn.cmd test -q`. The Books API uses test-only H2 with Flyway disabled; the Task Service also uses test-only H2.

Executed results: Books API **24 tests passed, 0 failures, 0 errors, 0 skipped**; Task Service **20 tests passed, 0 failures, 0 errors, 0 skipped**. These are automated H2 test results, separate from the live MySQL checks below.

## Live MySQL verification

The Books API started successfully on port `8081` and connected to MySQL `8.0.41`. Flyway validated both migrations and confirmed schema version `2`. The following requests succeeded:

- `GET /api/books`
- The paginated and sorted books endpoint
- `GET /api/authors`
- `GET /api/authors/1/books`
- `POST /api/books/1/borrow`

After borrowing, MySQL showed `available_copies = 4`, `version = 1`, and one borrowing-history record for book `1`.

Live API checks on `localhost:8081` also returned HTTP 409 when borrowing with no copies available and when deleting a book with borrowing history. These were live API responses; MySQL directly confirmed the inventory update and borrowing-ledger record. Transaction rollback and optimistic locking were verified through automated H2 tests, not live MySQL. No live PostgreSQL verification is claimed.

Eleven Day 33 screenshots are present in `Daily_Tasks/day-33-spring-data-jpa/evidence/`. They document pagination, author/book relationship, successful borrowing and MySQL persistence, no-copy and delete conflicts, H2 rollback/optimistic-lock tests, Task Service H2 concurrency, and both test-suite results. Existing Day 32 screenshots remain with Day 32.
