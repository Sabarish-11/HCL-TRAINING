# Assignment 06 - Spring Core, Spring Boot, and REST

## 1. Assignment Objective

Build a beginner-friendly REST service for managing student records. The application demonstrates Spring dependency injection, layered responsibilities, HTTP CRUD operations, Jakarta Bean Validation, centralized exception handling, and OpenAPI documentation.

## 2. Technologies

- Java 21
- Apache Maven
- Spring Boot 4.2.0
- Spring MVC
- Jakarta Bean Validation
- Springdoc OpenAPI 3.2.1 and Swagger UI
- JUnit Jupiter and Spring Boot Test

The service uses an in-memory repository. Records are held for the lifetime of the running application and reset when it restarts. A database is not required by this assignment.

## 3. Architecture

The project separates HTTP handling, business rules, persistence operations, and API models:

| Package | Responsibility |
|---|---|
| `controller` | Maps HTTP requests to service operations and returns HTTP status codes and response bodies. |
| `service` | Applies student management rules, including email uniqueness and partial updates. |
| `repository` | Defines storage operations and provides an in-memory implementation. |
| `entity` | Represents the internal student record. |
| `dto` | Defines validated request data and response/error formats exposed by the API. |
| `exception` | Defines domain exceptions and maps errors to consistent HTTP responses. |
| `config` | Provides the OpenAPI title and description. |

Spring creates and connects the repository, service, and controller through constructor injection.

## 4. Project Structure

```text
assignment-06-spring-core-boot-rest/
├── pom.xml
├── README.md
├── .gitignore
├── evidence/
└── src/
    ├── main/
    │   ├── java/com/hcl/assignment06/
    │   │   ├── Assignment06Application.java
    │   │   ├── config/OpenApiConfiguration.java
    │   │   ├── controller/StudentController.java
    │   │   ├── dto/
    │   │   ├── entity/Student.java
    │   │   ├── exception/
    │   │   ├── repository/
    │   │   └── service/StudentService.java
    │   └── resources/application.properties
    └── test/java/com/hcl/assignment06/
        ├── dto/StudentRequestValidationTest.java
        └── service/StudentServiceTest.java
```

## 5. Student Fields and Validation

| Field | Type | Rules |
|---|---|---|
| `id` | `Long` | Assigned by the repository; clients do not supply it. |
| `firstName` | `String` | Required, non-blank, at most 50 characters. |
| `lastName` | `String` | Required, non-blank, at most 50 characters. |
| `email` | `String` | Required, valid email address, at most 120 characters, unique ignoring case. |
| `age` | `Integer` in requests, `int` in the entity/response | Required for create/replace; from 16 through 100. |
| `course` | `String` | Required, non-blank, at most 100 characters. |

PATCH fields are optional. Supplied values are validated, and an empty PATCH body is rejected.

## 6. API Endpoints

Base path: `/api/students`

| Method | Path | Purpose | Success response |
|---|---|---|---|
| GET | `/api/students` | Retrieve all students, ordered by ID | `200 OK`, JSON array |
| GET | `/api/students/{id}` | Retrieve one student | `200 OK`, JSON student |
| POST | `/api/students` | Create a student | `201 Created`, JSON student and `Location` header |
| PUT | `/api/students/{id}` | Replace all editable fields | `200 OK`, JSON student |
| PATCH | `/api/students/{id}` | Update only supplied fields | `200 OK`, JSON student |
| DELETE | `/api/students/{id}` | Delete a student | `204 No Content` |

### Example create request

```json
{
  "firstName": "Asha",
  "lastName": "Nair",
  "email": "asha.nair@example.com",
  "age": 20,
  "course": "Computer Science"
}
```

### Example student response

```json
{
  "id": 1,
  "firstName": "Asha",
  "lastName": "Nair",
  "email": "asha.nair@example.com",
  "age": 20,
  "course": "Computer Science"
}
```

### Example partial update

```json
{
  "course": "Software Engineering"
}
```

### Example validation error

```json
{
  "timestamp": "2026-12-17T07:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/students",
  "validationErrors": {
    "email": "Email must be a valid email address",
    "age": "Age must be at least 16"
  }
}
```

The timestamp in this example is illustrative. The service supplies the actual request time.

## 7. Validation and Error Handling

Create and replace endpoints use `@Valid` with Jakarta constraints on `StudentRequest`. PATCH uses a separate DTO so omitted fields remain optional while supplied values still receive constraint checks.

`GlobalExceptionHandler` uses `@RestControllerAdvice` to return the same error fields for validation failures (`400`), missing students (`404`), duplicate emails (`409`), malformed requests (`400`), and unexpected server errors (`500`). Unexpected error responses do not expose internal exception details.

## 8. Run the Application

From this assignment directory, start the service with:

```bash
mvn spring-boot:run
```

The service listens on `http://localhost:8080`. Stop it with `Ctrl+C`.

## 9. OpenAPI and Swagger UI

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

Swagger UI allows the endpoints to be reviewed and called interactively. OpenAPI operation summaries and schema examples are included in the source annotations.

## 10. Automated Tests

Run all tests from this directory:

```bash
mvn test
```

Verification result: **9 tests run, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS.** Tests cover service CRUD behavior, PATCH behavior, missing students, duplicate email handling, empty PATCH requests, and Bean Validation constraints.

## 11. Evidence

The `evidence/` folder contains screenshots captured from the running application and endpoint testing:

| Screenshot | What it demonstrates |
|---|---|
| `evidence/swagger-ui-endpoints.png` | Swagger UI displaying the Student Management API and its six REST operations. |
| `evidence/endpoint-test-success.png` | A successful `GET /api/students` response showing the student list. This screenshot does not demonstrate `POST` creation. |
| `evidence/endpoint-test-post.png` | A successful `POST /api/students` response with `201 Created`, the new student response body, and the `Location` header. |
| `evidence/endpoint-test-validation-error.png` | A `400 Bad Request` response with field validation errors for invalid student input. |
| `evidence/endpoint-test-duplicate-email.png` | A `409 Conflict` response when a student is submitted with an email address that already exists. |
