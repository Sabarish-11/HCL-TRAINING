# Assignment 10 - SOLID Principles and Design Patterns

## Overview

This independent Spring Boot project demonstrates SOLID principles and small, practical design patterns using an in-memory Student API.

## Technology

- Java 21
- Maven
- Spring Boot 4.2.0
- Spring MVC and Jakarta Validation
- JUnit 5 and Mockito

## Architecture

The project separates HTTP controllers, validation, registration coordination, repositories, notifications, strategies, factories, adapters, and DTOs.

```text
controller -> service -> repository / validator / EmailSender
                         |
                         +-> StudentRepository implementation
                         +-> StudentValidator
                         +-> EmailSender implementation

GradeController -> GradingService -> GradingStrategy
                                    +-> PercentageGradingStrategy
                                    +-> WeightedGradingStrategy
                                    +-> GradingStrategyFactory
```

## Run

From the project directory:

```powershell
cd Assignments\assignment-10-solid-design-patterns
mvn.cmd spring-boot:run
```

Register a student:

```powershell
Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/students' `
  -ContentType 'application/json' `
  -Body '{"name":"Test Student","email":"test@example.com"}'
```

Calculate a percentage grade:

```powershell
Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/grades' `
  -ContentType 'application/json' `
  -Body '{"studentName":"Test Student","scores":[70,80,90],"strategy":"PERCENTAGE"}'
```

Calculate a weighted grade:

```powershell
Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/grades' `
  -ContentType 'application/json' `
  -Body '{"studentName":"Test Student","scores":[70,90,80],"strategy":"WEIGHTED"}'
```

Example weighted response:

```json
{
  "studentName": "Test Student",
  "strategy": "WEIGHTED",
  "result": 80.0,
  "grade": "DISTINCTION"
}
```

The weighted strategy averages coursework scores at 40% and uses the last score as a 60% final exam.

## SOLID Design

- **SRP:** validation, persistence, and email notification are separate classes.
- **OCP:** adding another grading strategy does not require changing `GradingService`.
- **LSP:** interchangeable strategy implementations satisfy `GradingStrategy`.
- **ISP:** small `StudentRepository`, `EmailSender`, and `GradingStrategy` interfaces expose only needed operations.
- **DIP:** `StudentRegistrationService` depends on interfaces and constructor-injected implementations.

Entities are not returned by controllers; DTOs define REST responses.

## Tests

Run:

```powershell
mvn.cmd test
```

JUnit 5 tests cover the SRP refactoring dependencies, constructor-injected mocks, strategy interchangeability, the builder, validation, and REST responses.

See [DESIGN-RATIONALE.md](./DESIGN-RATIONALE.md) for detailed sketches and pattern rationale.
