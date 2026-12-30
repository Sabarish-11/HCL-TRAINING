# Day 36 — Likely Demo Questions

## 1. What is the difference between Swagger UI and OpenAPI?

OpenAPI is the machine-readable API contract. It describes paths, HTTP methods, request and response schemas, parameters, status codes, and examples. Swagger UI is an interactive browser interface that reads that contract and allows a reviewer to execute endpoints.

In this project, `/v3/api-docs` returns the OpenAPI document and `/swagger-ui/index.html` presents that document in Swagger UI.

**Beginner answer:** OpenAPI is the API specification; Swagger UI is the visual page used to view and try it.

## 2. Why does the demo use the Task Service and not the Auth Service?

The Task Service source currently contains implemented REST controllers, Swagger/OpenAPI configuration, DTO examples, validation, health endpoints, and automated tests.

The Auth Service contains entities, repositories, services, security classes, and tests, but the current source tree contains no REST controller or Swagger dependency. Showing its proposed `/api/v1/auth/...` routes would therefore create a false demo claim.

**Beginner answer:** The Task Service is documented and working. The Auth Service is not currently Swagger-ready, so its REST endpoints remain proposed until controller implementation exists.
