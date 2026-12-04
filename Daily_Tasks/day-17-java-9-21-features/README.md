
# Day 17 - Java 9–21 Features

## Topic
Java 9–21 Features, Immutable Collections and Modern APIs.

## Concepts Covered

- **Records:** Used `Circle`, `Rectangle`, `Triangle` and `Invoice` records.
- **Compact Constructors:** Added validation for record data.
- **Sealed Interfaces:** The `Shape` interface permits only Circle, Rectangle and Triangle.
- **Pattern Matching:** Used pattern matching in a switch expression to calculate shape areas.
- **Switch Expressions:** Returned area calculations directly from switch cases.
- **Text Blocks:** Created a formatted invoice email template.
- **var:** Used local variable type inference.
- **Immutable Collections:** Demonstrated `List.of()`, `Set.of()` and `Map.of()`.
- **String Methods:** Demonstrated `strip()`, `isBlank()`, `lines()` and `repeat()`.

## Project Structure

```text
day-17-java-9-21-features/
├── src/
│   ├── main/
│   │   └── java/com/hcl/day17/
│   │       └── ModernJavaLab.java
│   └── test/
│       └── java/com/hcl/day17/
│           └── ModernJavaLabTest.java
├── evidence/
├── pom.xml
└── README.md
```

## How to Run

Build the project and run tests:

```powershell
mvn package
```

Run the application from the project directory:

```powershell
java -cp "target\classes" com.hcl.day17.ModernJavaLab
```

## Test Results

- Total tests: 8
- Passed: 8
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: BUILD SUCCESS

## Git Commit

```text
day-17: java-9-21-features
```

## Evidence

Screenshots of the application output and successful Maven test results are stored in the `evidence` folder.
