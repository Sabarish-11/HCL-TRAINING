# Assignment 4 — Maven, IDE, and Debugging

## 1. Student Details

- Student Name: Sabarish
- Assignment: 4 — Maven, IDE, and Debugging
- Programming Language: Java 21
- Build Tool: Apache Maven 3.10.0
- IDE Used: IntelliJ IDEA

## 2. Problem Statement

Create a standard Maven Java project, add an external dependency, execute Maven build phases, debug a logical defect using IDE breakpoints and variable inspection, and inspect a stack trace.

## 3. Project Structure

The project follows the standard Maven directory structure:

- `src/main/java` — application source code
- `src/test/java` — JUnit test code
- `pom.xml` — Maven configuration and dependency declaration
- `evidence` — screenshots of implementation and test results
- `debugging-report` — debugging documentation

## 4. External Dependency

**JUnit Jupiter 5.11.4**

JUnit Jupiter is declared with Maven test scope. It is used to write and execute automated unit tests for the discount calculator. These tests verify expected calculation results and help detect regressions after fixing the defect.

## 5. Implementation

### Discount Calculator

The application calculates the final price after applying a percentage discount.

Correct formula:

`Discount Amount = Original Price × Discount Percentage / 100`

`Discounted Price = Original Price − Discount Amount`

### Initial Logical Defect

The initial implementation assigned the percentage directly as the discount amount:

`double discountAmount = discountPercent;`

For an original price of 200.0 and a discount of 10%, this incorrectly subtracted 10.0 instead of 20.0.

### Debugging Using IntelliJ IDEA

A breakpoint was placed on the discount amount assignment. The debugger showed:

| Variable | Observed value |
|---|---:|
| originalPrice | 200.0 |
| discountPercent | 10.0 |
| discountAmount | 10.0 |

The variable values helped identify that the percentage was being treated as a fixed amount.

### Correction

The incorrect assignment was replaced with:

`double discountAmount = originalPrice * discountPercent / 100.0;`

The corrected program produced:

`Discounted price: 180.0`

## 6. Automated Tests

Three JUnit tests were executed:

| Test case | Expected result | Result |
|---|---:|---|
| 10% discount on 200 | 180.0 | Passed |
| 25% discount on 80 | 60.0 | Passed |
| 0% discount on 100 | 100.0 | Passed |

Maven test result: 3 tests run, 0 failures, 0 errors, 0 skipped.

## 7. Maven Build Results

The following Maven phases were executed successfully:

| Maven command | Result |
|---|---|
| `mvn validate` | BUILD SUCCESS |
| `mvn compile` | BUILD SUCCESS |
| `mvn test` | BUILD SUCCESS |
| `mvn package` | BUILD SUCCESS |

The generated JAR is:

`target/assignment-04-maven-debugging-1.0-SNAPSHOT.jar`

## 8. Stack Trace Inspection

A self-created stack-trace example intentionally passed a null student ID to a method that calls `trim()`.

### Observed exception

`java.lang.NullPointerException: Cannot invoke "String.trim()" because "studentId" is null`

### Stack trace locations

- `StudentLookupService.findById(StackTraceDemo.java:16)`
- `StackTraceDemo.main(StackTraceDemo.java:9)`

### Analysis

- Exception type: `NullPointerException`
- Likely source: The `studentId` argument is null.
- Failure location: The call to `studentId.trim()` in `findById()`.
- Next debugging step: Trace the source of the student ID, inspect the caller's input, and add null validation before calling `trim()`.

## 9. Learning Reflection

This assignment helped me understand the standard Maven project structure and how Maven manages validation, compilation, testing, and packaging. I learned how to use IntelliJ IDEA breakpoints and variable inspection to identify a logical defect instead of relying only on program output. I also learned how to read a Java stack trace, locate the failing method, and identify the likely cause of an exception.