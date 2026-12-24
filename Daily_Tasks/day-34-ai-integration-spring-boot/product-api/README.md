# Day 34 Product Management API

This is a first-pass Copilot-generated Spring Boot REST API intended for training review. It has not been independently reviewed and should not be treated as production-ready.

## Stack and design

- Java 21 and Spring Boot 4.1.3.
- Spring Web MVC, Spring Data JPA, Bean Validation, and H2.
- Controllers accept and return DTOs; JPA entities stay behind the service layer.
- `BigDecimal` is used for product prices.
- Collection reads return a page and allow sorting by `id`, `name`, `description`, `price`, or `quantity`.
- The default datasource is in-memory H2; no external database or credentials are required.

## Endpoints

| Method | Path | Success |
|---|---|---|
| POST | `/api/products` | 201 Created with the created product and `Location` header |
| GET | `/api/products/{id}` | 200 OK |
| GET | `/api/products` | 200 OK with paginated results |
| PUT | `/api/products/{id}` | 200 OK with the updated product |
| DELETE | `/api/products/{id}` | 204 No Content |

Example pagination and sorting request:

```text
GET /api/products?page=0&size=20&sort=name,asc
```

Page is zero-based. Page size must be between 1 and 100. Validation and malformed JSON errors return 400; a product that does not exist returns 404.

## Run and test

```powershell
mvn.cmd test
mvn.cmd spring-boot:run
```

Tests use H2 and do not require an external database. The implementation and tests are provided for review; passing tests alone do not establish production readiness.
