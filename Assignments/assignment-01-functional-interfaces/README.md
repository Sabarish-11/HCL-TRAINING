# Assignment 01 - Functional Interfaces in Java

## 1. Problem Statement

Create a Student class or record containing student ID, name, and marks. Store at least ten students in a collection. Use the following functional interfaces:

- **Predicate:** Filter students who scored 50 or above.
- **Function:** Convert each student into a formatted display string.
- **Consumer:** Print the formatted student details.

## 2. Approach and Implementation

1. Created a `Student` record containing student ID, name, and marks.
2. Used `List.of()` to store ten student records.
3. Defined a `Predicate<Student>` to check whether a student's marks are greater than or equal to 50.
4. Used a `Function<Student, String>` to convert student details into a readable string.
5. Used a `Consumer<String>` to print the formatted student information.
6. Connected these operations using Java Stream API methods: `filter()`, `map()`, and `forEach()`.

## 3. Functional Interfaces Explained

### Predicate

`Predicate<T>` represents a condition that returns a boolean value. In this assignment, it checks whether a student's marks are at least 50.

### Function

`Function<T, R>` accepts an input and produces an output. Here, it converts a Student object into a formatted String containing the student's ID, name, and marks.

### Consumer

`Consumer<T>` accepts a value and performs an operation without returning a result. Here, `System.out::println` prints each formatted student record.

## 4. Stream Operations Explained

- `filter()` selects only students who satisfy the passing condition.
- `map()` transforms each selected Student object into a formatted String.
- `forEach()` performs an action on each resulting element by printing it.

These operations allow collection processing without writing traditional loops for each step.

## 5. Technologies Used

- Java 21
- Maven
- JUnit 5
- Java Stream API

## 6. Execution Commands

Run the application:

```bash
mvn compile
java -cp target/classes com.hcl.assignment01.StudentFilterApp
```

Run automated tests:

```bash
mvn test
```

## 7. Output and Test Results

- Total students: 10
- Passed students: 7
- Failed students: 3
- Students scoring exactly 50 are included in the passed list.

**Automated test results:**
- Tests run: 5
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: BUILD SUCCESS

Application output screenshot: `evidence/assignment-01-application-output.png`

## 8. Learning Reflection

This assignment helped me understand how Java functional interfaces simplify operations on collections. I learned how Predicate evaluates conditions, Function transforms data, and Consumer performs actions. I also practiced using Stream API operations to filter, transform, and process student records in a clean and readable way.