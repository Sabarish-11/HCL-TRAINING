# Day 26 - Spring Boot Fundamentals

## Objective

Build a Spring Boot application to understand Spring Boot starters, auto-configuration, project structure, externalized configuration, configuration properties, environment profiles, and Actuator.

## Technology Stack

- Java 21
- Spring Boot 4.1.3
- Maven
- Spring Web MVC
- Spring Boot Actuator
- Spring Boot Configuration Processor
- Spring Boot DevTools
- YAML configuration

## Project Structure

```text
day-26-spring-boot-fundamentals/
|
|-- README.md
|
|-- evidence/
|   |-- dev-profile-config.png
|   |-- dev-actuator-health.png
|   |-- prod-profile-config.png
|   |-- prod-actuator-health.png
|   |-- auto-configuration-positive-matches.png
|   |-- auto-configuration-negative-matches.png
|   |-- test-results.png
|
|-- spring-boot-fundamentals/
    |-- .mvn/
    |-- .gitattributes
    |-- .gitignore
    |-- HELP.md
    |-- mvnw
    |-- mvnw.cmd
    |-- pom.xml
    |
    |-- src/
        |-- main/
        |   |-- java/
        |   |   |-- com/
        |   |       |-- hcltraining/
        |   |           |-- day26/
        |   |               |-- SpringBootFundamentalsApplication.java
        |   |               |-- controller/
        |   |               |   |-- ConfigurationController.java
        |   |               |-- properties/
        |   |                   |-- AppProperties.java
        |   |
        |   |-- resources/
        |       |-- application.yaml
        |       |-- application-dev.yaml
        |       |-- application-prod.yaml
        |
        |-- test/
            |-- java/
                |-- com/
                    |-- hcltraining/
                        |-- day26/
                            |-- SpringBootFundamentalsApplicationTests.java
```

## Implementation

### 1. Spring Boot Application

- Created the application using Spring Initializr.
- Used `@SpringBootApplication` for Spring Boot configuration and auto-configuration.
- Used `@ConfigurationPropertiesScan` to discover configuration properties classes.

### 2. Externalized Configuration

Created `AppProperties` using `@ConfigurationProperties(prefix = "app")`.

The application uses three configurable settings:

- `app.name`
- `app.welcome-message`
- `app.maximum-items`

`ConfigurationController` exposes these values through `GET /api/config`.

### 3. Environment Profiles

Configured separate YAML files for default, development, and production environments.

| Setting | Default | Development | Production |
|---|---|---|---|
| Server port | 8080 | 8081 | 8082 |
| Welcome message | Default environment | Development environment | Production environment |
| Maximum items | 5 | 10 | 100 |

### 4. Actuator

Configured Spring Boot Actuator to expose:

- `/actuator/health`
- `/actuator/info`

Verified the health endpoint in both development and production profiles. Both returned `UP`.

### 5. Auto-configuration Report

Started the application with the `--debug` argument and inspected the Spring Boot Conditions Evaluation Report.

Reviewed positive matches, negative matches, and auto-configuration decisions.

## Running the Application

Run these commands from the `spring-boot-fundamentals` directory.

### Run Automated Tests

```powershell
.\mvnw.cmd test
```

### Start with Development Profile

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Application URL: `http://localhost:8081`

### Start with Production Profile

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

Application URL: `http://localhost:8082`

### Inspect Auto-configuration

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev" "-Dspring-boot.run.arguments=--debug"
```

## API Verification

### Configuration Endpoint

Development:

```powershell
Invoke-RestMethod http://localhost:8081/api/config | ConvertTo-Json -Depth 5
```

Expected values:

- Name: `spring-boot-fundamentals`
- Welcome message: `Development environment`
- Maximum items: `10`
- Active profile: `dev`

Production:

```powershell
Invoke-RestMethod http://localhost:8082/api/config | ConvertTo-Json -Depth 5
```

Expected values:

- Name: `spring-boot-fundamentals`
- Welcome message: `Production environment`
- Maximum items: `100`
- Active profile: `prod`

### Actuator Health

Development:

```powershell
Invoke-RestMethod http://localhost:8081/actuator/health
```

Production:

```powershell
Invoke-RestMethod http://localhost:8082/actuator/health
```

Expected status: `UP`.

## Test Results

Three automated tests verify:

1. Spring application context loads successfully.
2. Development configuration properties are bound correctly.
3. Development profile is active.

Latest verified result:

```text
Tests run: 3
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

## Learning Outcomes

- Understood Spring Boot starters and auto-configuration.
- Practiced externalized configuration using YAML.
- Used `@ConfigurationProperties` to bind application settings.
- Configured and tested development and production profiles.
- Used Actuator to monitor application health.
- Inspected the auto-configuration conditions report.

## Completion Checklist

- [x] Spring Boot application created.
- [x] Web MVC and Actuator configured.
- [x] Three application settings externalized.
- [x] Development and production profiles configured.
- [x] Development profile tested.
- [x] Production profile tested.
- [x] Actuator health verified in both profiles.
- [x] Auto-configuration report inspected.
- [x] Three automated tests passed.
- [x] All seven evidence screenshots saved.
