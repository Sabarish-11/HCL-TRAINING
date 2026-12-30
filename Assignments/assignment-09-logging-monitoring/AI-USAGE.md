# AI Usage

## Copilot Prompts

Representative prompts used for this implementation:

1. "Inspect Assignment 08 pom.xml and project structure and use matching Spring Boot 4.2.0 and Java 21 conventions."
2. "Create an independent Student REST API with controller, service, repository, DTO, validation, and centralized exception handling."
3. "Implement a sanitized servlet correlation-ID filter with MDC cleanup and a Logback console pattern."
4. "Add JUnit 5 and MockMvc tests for correlation IDs, validation logging, service failures, and API responses."
5. "Create README, monitoring checklist, and sanitized sample logs without credentials or personal information."

## Generated Implementation

Copilot generated the initial Maven configuration, Java source structure, filter, exception handling, tests, Logback settings, README, and monitoring documentation.

## Human Verification

The author/reviewer should verify:

- Java 21 and Maven are installed.
- Assignment 08 was used only as a convention reference and was not modified.
- All class and package names match the requested project location.
- MockMvc tests pass and the test report contains no failures or errors.
- Startup, validation, and service-failure logs use INFO, WARN, and ERROR respectively.
- The response header and MDC contain only validated or generated correlation IDs.
- Logs contain neither request bodies nor sensitive values.
- `/actuator/health` returns an UP status.
- The evidence folder contains only approved screenshots or is left ready for submission evidence.

## Recorded Verification

- `mvn.cmd test` was run from the project directory.
- The run completed with `BUILD SUCCESS`: 8 tests, 0 failures, 0 errors, and 0 skipped.
- Live smoke checks verified `/actuator/health`, successful student creation, a `404` student response, and `X-Correlation-ID` headers.
