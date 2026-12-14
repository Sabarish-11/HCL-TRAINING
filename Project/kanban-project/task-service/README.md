# Kanban Task Service

## Overview

The Kanban Task Service is an independent Spring Boot microservice that provides the initial foundation for task-related functionality in the Kanban application.

This implementation establishes the service structure, REST API endpoints, environment-specific configuration, application health monitoring, and automated tests.

The service is designed to be extended with task management and database integration in subsequent development stages.

## Technology Stack

| Technology | Version / Details |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.1 |
| Maven | 3.9.16 via Maven Wrapper |
| Spring Web MVC | REST API development |
| Spring Boot Actuator | Application monitoring |
| JUnit 5 | Automated testing |
| MockMvc | Controller testing |
| YAML | Application configuration |

## Project Structure

```text
task-service/
|-- .mvn/
|   `-- wrapper/
|       `-- maven-wrapper.properties
|-- src/
|   |-- main/
|   |   |-- java/com/hcltraining/task/
|   |   |   |-- controller/
|   |   |   |   `-- TaskController.java
|   |   |   |-- dto/
|   |   |   |   |-- TaskServiceHealthResponse.java
|   |   |   |   `-- TaskServiceInfoResponse.java
|   |   |   |-- service/
|   |   |   |   `-- TaskService.java
|   |   |   `-- TaskServiceApplication.java
|   |   `-- resources/
|   |       |-- application.yaml
|   |       |-- application-dev.yaml
|   |       `-- application-prod.yaml
|   `-- test/
|       `-- java/com/hcltraining/task/
|           |-- TaskServiceApplicationTests.java
|           |-- TaskControllerTests.java
|           |-- TaskServiceDevProfileTests.java
|           `-- TaskServiceProdProfileTests.java
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
`-- README.md
```

## Application Architecture

The service follows a layered architecture:

### Controller Layer

`TaskController.java`

- Handles incoming HTTP requests.
- Exposes task service health and information endpoints.
- Delegates operations to the service layer.

### Service Layer

`TaskService.java`

- Contains the service-level logic.
- Provides service health information.
- Retrieves the active Spring profile through Spring's Environment abstraction.
- Uses constructor-based dependency injection.

### DTO Layer

- `TaskServiceHealthResponse.java`
- `TaskServiceInfoResponse.java`

Defines structured response objects returned by the REST API.

### Application Entry Point

`TaskServiceApplication.java`

Starts the Spring Boot application using `@SpringBootApplication`.

## REST API

Base path: `/api/tasks`

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tasks/health` | Returns Task Service status |
| GET | `/api/tasks/info` | Returns service name and active profile |

### Health Endpoint

Request:

```http
GET /api/tasks/health
```

Example response:

```json
{
  "serviceName": "task-service",
  "status": "UP"
}
```

### Information Endpoint

Request:

```http
GET /api/tasks/info
```

Example response when running with the development profile:

```json
{
  "serviceName": "task-service",
  "activeProfile": "dev"
}
```

When no profile is explicitly activated, the response reports `default`.

## Spring Boot Actuator

The application exposes the following monitoring endpoints:

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Reports application health |
| `/actuator/info` | Provides application information |

Only the `health` and `info` endpoints are exposed over HTTP.

Health details are configured differently for each environment:

- Development: Component health details are visible.
- Production: Detailed component health information is hidden.

## Environment Configuration

The application uses separate YAML configuration files.

| Configuration | Server Port | Health Details |
|---|---:|---|
| `application.yaml` | 8080 by default | Hidden |
| `application-dev.yaml` | 8083 | Visible |
| `application-prod.yaml` | 8084 | Hidden |

### Run in Development

From the Task Service directory:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Application URL:

```text
http://localhost:8083
```

### Run in Production

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Application URL:

```text
http://localhost:8084
```

### Verify the Endpoints

Development example:

```powershell
Invoke-RestMethod http://localhost:8083/api/tasks/health
Invoke-RestMethod http://localhost:8083/api/tasks/info
Invoke-RestMethod http://localhost:8083/actuator/health
```

Production example:

```powershell
Invoke-RestMethod http://localhost:8084/api/tasks/health
Invoke-RestMethod http://localhost:8084/api/tasks/info
Invoke-RestMethod http://localhost:8084/actuator/health
```

## Automated Testing

The project includes four test classes covering application startup, REST API behavior, and environment-specific configuration.

| Test Class | Test Cases |
|---|---:|
| `TaskServiceApplicationTests` | 1 |
| `TaskControllerTests` | 2 |
| `TaskServiceDevProfileTests` | 3 |
| `TaskServiceProdProfileTests` | 3 |
| **Total** | **9** |

### Run Tests

```powershell
.\mvnw.cmd test
```

### Verified Test Results

- Tests run: 9
- Failures: 0
- Errors: 0
- Skipped: 0
- Build result: SUCCESS

Both development and production configurations have also been verified by running the application and checking their respective endpoints.

## Build the Application

To package the application:

```powershell
.\mvnw.cmd package
```

The generated JAR file is created under the `target` directory.

## Current Implementation Scope

Implemented:

- Spring Boot application setup.
- Independent Task Service structure.
- REST controller and service layers.
- Response DTOs.
- Constructor-based dependency injection.
- Development and production profiles.
- Actuator health and info endpoints.
- Automated application, controller, and profile tests.

Planned for future development:

- Task domain entity and repository.
- Database integration and persistence.
- Task creation, retrieval, updating, and deletion.
- Integration with the Kanban project and authentication service.

Database integration is intentionally deferred until the task-related database schema is established.

## Kanban Project Integration

Task Service is located inside:

```text
Project/kanban-project/task-service/
```

It is maintained independently from the existing Auth Service and currently runs without a database connection.

The service provides the foundation for implementing task management functionality in the Kanban application.
