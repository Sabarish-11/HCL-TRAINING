# Assignment 04 - Maven, IDE, and Debugging

## 1. Problem Statement

Create a standard Maven Java project, add an external dependency, execute Maven build phases, debug a logical programming defect using IntelliJ IDEA, and analyse a Java stack trace.

## 2. Implementation Approach

1. Create a Java 21 Maven project with the standard directory structure.
2. Configure JUnit Jupiter 5.11.4 as a test dependency.
3. Implement a discount calculator.
4. Identify and correct a logical defect using IntelliJ IDEA breakpoints and variable inspection.
5. Write JUnit tests to verify discount calculations.
6. Create an intentional NullPointerException example to practise stack-trace analysis.
7. Execute Maven validation, compilation, testing, and packaging.

## 3. Concepts Explained

### Maven

Maven is a build automation and dependency management tool. The `pom.xml` file defines project information, Java version, dependencies, and build plugins.

### IDE Debugging

Breakpoints pause program execution at a specific line. Variable inspection helps identify incorrect values and understand program behaviour.

### JUnit Testing

JUnit Jupiter is used to write automated unit tests. Three test cases verify the discount calculator, including 10%, 25%, and 0% discounts.

### Stack Trace

A stack trace helps identify where an exception occurred and which methods were involved. The example demonstrates a NullPointerException caused by calling `trim()` on a null student ID.

## 4. Technologies

- Java 21
- Apache Maven 3.10.0
- IntelliJ IDEA
- JUnit Jupiter 5.11.4

## 5. Run the Application

```bash
mvn compile
java -cp target/classes com.hcl.assignment04.DiscountCalculator
```

Expected output:

```text
Discounted price: 180.0
```

## 6. Run Tests

```bash
mvn test
```

Expected result: 3 tests run, 0 failures, 0 errors, 0 skipped.

## 7. Maven Build Commands

```bash
mvn validate
mvn compile
mvn test
mvn package
```

All four Maven commands completed successfully.

## 8. Expected Results

- Discounted price for 200 at 10%: 180.0
- Discounted price for 80 at 25%: 60.0
- Discounted price for 100 at 0%: 100.0
- Automated tests: 3 passed
- Maven validation: BUILD SUCCESS
- Maven compilation: BUILD SUCCESS
- Maven testing: BUILD SUCCESS
- Maven packaging: BUILD SUCCESS
- Stack-trace example: NullPointerException identified and analysed

## 9. Evidence

Screenshots documenting the project structure, debugging process, corrected output, Maven test, compile and package results, and stack-trace analysis are available in the `evidence/` folder.

## 10. Learning Reflection

This assignment improved my understanding of Maven project structure, dependency management, and build lifecycle. I learned to use IntelliJ IDEA breakpoints and variable inspection to identify logical defects, write automated tests using JUnit, and analyse Java stack traces to locate exceptions and their causes.