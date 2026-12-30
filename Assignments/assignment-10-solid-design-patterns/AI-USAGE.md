# AI Usage

## Copilot Prompts

Representative prompts used to develop this assignment:

1. "Inspect Assignment 08 and Assignment 09 and follow their Java 21 and Spring Boot 4.2.0 conventions."
2. "Create an intentionally SRP-violating Student service and refactor it into validator, repository, email sender, and registration service."
3. "Implement percentage and weighted grading strategies with constructor injection and interchangeable implementations."
4. "Use Mockito to test interface dependencies and JUnit/MockMvc to test REST behavior."
5. "Document Factory, Adapter, Repository, Builder, and overengineering without unnecessary implementations."

## AI-Generated Suggestions

Copilot produced the initial project structure, interfaces, implementations, factory, adapter, builder, tests, and design documentation.

## Human Verification

The author should verify:

- The intentionally problematic class is clearly identified as a demonstration, not a recommended design.
- The refactored service uses interfaces and constructor injection.
- Mockito tests verify interactions rather than external infrastructure.
- Percentage and weighted strategies produce their documented results.
- The REST responses use DTOs and never expose `Student` entities directly.
- Validation is enforced by Bean Validation and the service validator.
- Maven test reports contain no failures or errors.
- No files outside Assignment 10 were modified.

## Recorded Verification

- `mvn.cmd test` was run from the project directory.
- The run completed with `BUILD SUCCESS`.
- Maven reported 8 tests, 0 failures, 0 errors, and 0 skipped.
