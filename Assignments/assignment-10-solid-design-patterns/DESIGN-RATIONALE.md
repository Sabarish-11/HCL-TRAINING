# Design Rationale

## 1. Single Responsibility Principle

`ProblematicStudentService` intentionally combines three responsibilities:

```text
ProblematicStudentService
├── validates name and email
├── writes student persistence logic
└── sends an email
```

It violates SRP because validation rules, database technology, and email delivery may change independently. A validation update, database migration, or email-provider outage would all require a change in the same class. It is also difficult to test independently.

The refactoring separates the workflow:

```text
StudentRegistrationService
├── StudentValidator
├── StudentRepository
│   └── InMemoryStudentRepository
└── EmailSender
    └── LoggingEmailSender / LegacyEmailSenderAdapter
```

`StudentRegistrationService` coordinates the workflow but does not implement validation, persistence, or notification. The repository and email sender are interfaces, allowing mock replacement in tests.

## 2. Strategy Pattern

The `GradingStrategy` interface has interchangeable implementations:

```text
GradingStrategy
├── PercentageGradingStrategy
└── WeightedGradingStrategy

GradingService --> GradingStrategy
       |
       +--> GradingStrategyFactory
```

Percentage grading averages all scores. Weighted grading uses 40% coursework and 60% of the final score. `GradingService` receives a strategy and does not contain percentage-versus-weighted branches. The factory selects a named implementation for the REST API.

Switching strategies requires selecting a different implementation or factory name; the service itself remains unchanged.

## 3. Dependency Inversion and Constructor Injection

High-level classes depend on interfaces:

- `StudentRegistrationService` depends on `StudentValidator`, `StudentRepository`, and `EmailSender`.
- `GradingService` depends on `GradingStrategy` and `GradingStrategyFactory`.

Each dependency is supplied through a public constructor. This makes implementations replaceable and allows JUnit/Mockito tests to verify interactions without external infrastructure.

The Spring container supplies concrete beans. Mockito tests verify that the service calls the validator, repository, and email abstraction in the correct workflow.

## 4. Factory Use Case

**Appropriate use case:** create the desired grading algorithm from a user/API name.

```text
GradingStrategyFactory.create("WEIGHTED")
    -> WeightedGradingStrategy
```

The factory is implemented because object selection is a real responsibility and keeps named configuration out of `GradingService`.

## 5. Adapter Use Case

**Appropriate use case:** integrate a legacy email API that exposes `queueForAddress(address, subject, body)` with the application's `EmailSender` interface.

```text
StudentRegistrationService
        |
        v
EmailSender
        |
        v
LegacyEmailSenderAdapter
        |
        v
LegacyEmailClient.queueForAddress(...)
```

The adapter is implemented so the registration service does not depend on legacy API details.

## 6. Repository Use Case

**Appropriate use case:** isolate domain code from storage details.

```text
StudentRegistrationService --> StudentRepository --> InMemoryStudentRepository
```

The repository abstraction is implemented in-memory. A database implementation could be added later without changing `StudentRegistrationService`.

## 7. Builder Use Case

**Appropriate use case:** construct a `Student` with several optional or mandatory fields while keeping validation at construction time.

```text
new StudentBuilder()
    .name("Test Student")
    .email("test@example.com")
    .build()
```

The builder is implemented and useful while a student gains more fields. For this small DTO, the builder also demonstrates the pattern without adding an excessive framework.

## 8. Overengineering

A pattern is useful only when it solves an actual change or integration problem. Applying a pattern without that problem adds classes, indirection, and configuration.

Practical example: wrapping an array of three scores in an AbstractGradingFactoryProviderRegistry for a fixed one-form application is overengineering. The extra registry must be learned, configured, and tested while providing no useful variation.

The project therefore implements only the patterns with meaningful roles: Strategy, Factory, Adapter, Repository, and Builder. It does not add command, observer, decorator, or custom dependency-injection frameworks solely as demonstrations.
