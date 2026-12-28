# Assignment 08 - Backend Testing and Code Quality

## 1. Objective

Build a small Student Grade REST service and use unit, Mockito, and MockMvc tests to verify its behavior. Maven JaCoCo generates HTML and XML coverage reports during the verification phase.

## 2. Technologies

- Java 21
- Apache Maven
- Spring Boot 4.2.0
- Spring MVC and Jakarta Bean Validation
- JUnit 5, JUnit 5 parameterized tests, Mockito, and MockMvc
- JaCoCo 0.8.14

The repository is in-memory so the project stays standalone and does not require a database.

## 3. Grade Rules

| Marks | Grade |
|---:|---|
| 0-49 | FAIL |
| 50-74 | PASS |
| 75-100 | DISTINCTION |

Marks below 0 or above 100 are rejected. The request also requires a non-blank student name of at most 100 characters.

## 4. Project Structure

```text
assignment-08-backend-testing-code-quality/
├── pom.xml
├── README.md
├── AI-USAGE.md
├── QUALITY-SUMMARY.md
└── src/
    ├── main/java/com/hcl/assignment08/
    │   ├── Assignment08Application.java
    │   ├── controller/StudentController.java
    │   ├── dto/
    │   ├── exception/
    │   ├── model/
    │   ├── repository/
    │   └── service/
    └── test/java/com/hcl/assignment08/
        ├── controller/StudentControllerIntegrationTest.java
        └── service/
```

The controller handles HTTP, DTOs define and validate the API contract, the service calculates and retrieves student data, and the repository abstracts storage. Dependencies are supplied through constructors.

## 5. API

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/api/students` | Validate input, calculate grade, and create a student | `201 Created`, response body, and `Location` header |
| GET | `/api/students/{id}` | Retrieve a student | `200 OK` |

Example request:

```json
{
  "name": "Maya Patel",
  "marks": 75
}
```

Example response:

```json
{
  "id": 1,
  "name": "Maya Patel",
  "marks": 75,
  "grade": "DISTINCTION"
}
```

Validation errors and missing students are returned through the global exception handler as structured JSON with status, error, message, and request path.

## 6. Run and Test

Run the application from this directory:

```powershell
mvn spring-boot:run
```

Run the complete test suite:

```powershell
mvn test
```

Run all tests and generate coverage reports:

```powershell
mvn -f Assignments\assignment-08-backend-testing-code-quality\pom.xml clean verify
```

For the submission, test execution reports are copied into `reports/` as XML and TXT files. The packaged JaCoCo report is under `coverage/`, with `coverage/index.html` as its entry point and `coverage/jacoco.xml` as the XML report. The generated originals remain under `target/`; the entire Maven target directory is not included in the submission.

After running `clean verify` from the repository root, refresh the packaged reports with:

```powershell
$project = 'Assignments\assignment-08-backend-testing-code-quality'
New-Item -ItemType Directory -Force "$project\reports" | Out-Null
Get-ChildItem "$project\target\surefire-reports" -File |
    Where-Object { $_.Extension -eq '.xml' -or $_.Extension -eq '.txt' } |
    Copy-Item -Destination "$project\reports" -Force
New-Item -ItemType Directory -Force "$project\coverage" | Out-Null
Copy-Item "$project\target\site\jacoco\*" "$project\coverage" -Recurse -Force
Copy-Item "$project\target\site\jacoco\jacoco.xml" "$project\coverage\jacoco.xml" -Force
```

JaCoCo execution data is generated at `target/jacoco.exec`; it is not part of the packaged reports.

## 7. Tests

- `GradeCalculatorTest` uses JUnit 5 parameterized tests for all six required boundary marks and checks both out-of-range values.
- `StudentServiceTest` uses Mockito to mock `StudentRepository`, verifies successful and missing lookups, confirms the exact repository interactions, and tests create behavior.
- `StudentControllerIntegrationTest` exercises the application through MockMvc for successful creation, invalid marks, and a missing student.

## 8. Coverage: Meaning and Limitations

JaCoCo measures which compiled instructions, lines, methods, classes, and branches ran during the test suite. It helps identify unexercised code and is useful alongside assertions and review.

Coverage does **not** prove that behavior is correct, that every important scenario was tested, that requirements are complete, or that the application is secure or production-ready. A test can execute code without making a meaningful assertion. Coverage percentages must be interpreted with the actual tests and requirements.

See [QUALITY-SUMMARY.md](./QUALITY-SUMMARY.md) for the recorded test and coverage results and for code-quality tooling availability.
