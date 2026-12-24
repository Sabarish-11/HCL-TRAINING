# Day 34 Product API — AI Usage and Review Log

## Initial Copilot prompt

```text
I am completing Day 34 of my Spring Boot training: AI Integration with Spring Boot.

Create a complete Spring Boot Product Management REST API in:

`Daily_Tasks/day-34-ai-integration-spring-boot/product-api/`

Requirements:

1. Use Java 21, Spring Boot, Spring Web MVC, Spring Data JPA, Bean Validation, and H2 for testing.
2. Create a Product entity with:

- id
- name
- description
- price
- quantity
3. Implement:

- POST /api/products
- GET /api/products/{id}
- GET /api/products
- PUT /api/products/{id}
- DELETE /api/products/{id}
4. Use separate ProductRequest and ProductResponse DTOs. Never expose JPA entities directly from controllers.
5. Implement controller, service, repository, DTO, entity, and exception-handling layers.
6. Use constructor injection.
7. Add Bean Validation constraints and use @Valid.
8. Use appropriate HTTP status codes, including 201 Created, 200 OK, 204 No Content, 400 Bad Request, and 404 Not Found.
9. Add pagination and sorting to the GET collection endpoint using Pageable and Page.
10. Use @Transactional appropriately for write operations.
11. Add automated tests for CRUD, validation, pagination, and error handling.
12. Configure H2 for tests and do not require an external database.
13. Keep REST resource URLs noun-based, without action verbs.
14. Do not use hardcoded credentials.

Important training requirement:
This is a first-pass Copilot-generated implementation that I will review for common AI mistakes. Do not claim the implementation is verified or production-ready. Generate the code and tests, then provide a list of generated files and a short explanation of the design decisions.

Do not modify any files outside the specified product-api directory.
```

## Review findings and changes

1. **Product IDs:** Product GET, PUT, and DELETE now reject IDs less than or equal to zero with HTTP 400. The `zeroAndNegativeProductIdsReturnProblemDetail` integration test exercises IDs `0` and `-1` on all three routes.
2. **Negative pages:** The collection endpoint checks the raw `page` request parameter before creating the `PageRequest`; negative values return HTTP 400. Covered by `invalidPaginationAndSortReturnProblemDetail`.
3. **Page-size range:** The endpoint explicitly accepts sizes 1 through 100 and rejects values outside that range. The integration tests cover size `0`, `-1`, and `101`; the collection test covers successful requests at sizes `1` and `100`.
4. **Consistent client errors:** Invalid IDs, pagination values, and unsupported sort fields use `InvalidRequestException` and the shared RFC-style `ProblemDetail` response (`type`, `title`, `status`, `detail`, and `instance`). Type-conversion errors also receive a generic client-safe response rather than exposing exception internals. Tests assert the response shape and expected messages.
5. **PUT validation:** Added `invalidPutFieldsReturnProblemDetail`, which submits an invalid name, price, and quantity and asserts HTTP 400 with field errors. `@Valid` remains on the PUT body.
6. **Malformed JSON:** Added `malformedJsonReturnsProblemDetail`, which sends invalid JSON and asserts HTTP 400 with the expected `Malformed request` ProblemDetail. The error response does not expose parser details.
7. **Pagination and sorting:** Expanded integration coverage for negative page, zero/negative/oversized page size, unsupported sort fields, and valid boundary sizes. `Pageable`, `Page`, and the existing sort-field allowlist remain in use.

The initial test run exposed an incorrect `ProductMapper` import in `ProductService`; that import was corrected before the final test run.

## Test results

Command run from `product-api/`: `mvn.cmd test`

Final result: **9 tests passed, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS.** The tests use the configured in-memory H2 database. No MySQL or PostgreSQL database was used.

## Remaining limitations

This remains a first-pass training implementation, not an independently reviewed or production-ready system. Verification is limited to the included H2 integration tests. No external AI provider integration was specified or added, and no live-database, load, or security review was performed.

## Generated files and design decisions

The Product API is organized into separate application layers:

- `ProductApiApplication.java` — Spring Boot application entry point.
- `controller/ProductController.java` — REST endpoints and HTTP responses.
- `service/ProductService.java` — Product business operations and transaction boundaries.
- `repository/ProductRepository.java` — Spring Data JPA persistence.
- `entity/Product.java` — Product JPA entity.
- `dto/ProductRequest.java` — Validated incoming request.
- `dto/ProductResponse.java` — Outgoing response representation.
- `mapper/ProductMapper.java` — Converts between entity and DTO objects.
- `exception/` — Custom exceptions and centralized ProblemDetail handling.
- `src/test/` — Product API integration tests.
- `src/main/resources/application.properties` — Application and H2 configuration.
- `pom.xml` — Maven dependencies and build configuration.

Design decisions:
- Controllers use DTOs rather than exposing JPA entities.
- Constructor injection is used for dependencies.
- Business and persistence operations are separated into service and repository layers.
- Bean Validation protects incoming request data.
- Pagination and sorting are applied to collection requests.
- Write operations use transaction boundaries.
- H2 provides an isolated in-memory database for automated tests.