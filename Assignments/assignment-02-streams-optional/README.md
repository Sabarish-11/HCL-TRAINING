# Assignment 02 - Streams API and Optional in Java

## 1. Problem Statement

Extend student analytics using Java Stream API, Optional, switch expressions, and text blocks. Calculate passed student count, highest marks, average marks, safely search for a student, assign grades, and generate a formatted report.

## 2. Implementation Approach

1. Represent students using a Java record.
2. Use Stream API operations to calculate analytics.
3. Use Optional to safely handle student searches and the highest scorer.
4. Use OptionalDouble for average marks.
5. Use a switch expression to assign grades.
6. Use a Java text block to generate a readable report.

## 3. Concepts Explained

### Stream API

The Stream API processes collections declaratively. `filter()` selects matching students, `count()` counts passed students, `max()` finds the highest scorer, and `mapToInt().average()` calculates average marks.

### Optional

Optional represents a value that may or may not be present. `findFirst()` returns an Optional, allowing the program to handle missing students safely without directly relying on null values.

### Switch Expression

The switch expression maps marks to grades and returns a value directly. It makes grade assignment concise and readable.

### Text Blocks

Java text blocks use triple quotes to create multiline strings. They make the student analytics report easier to format and maintain.

## 4. Technologies

- Java 21
- Maven
- JUnit 5
- Java Stream API

## 5. Run the Application

```bash
mvn compile
java -cp target/classes com.hcl.assignment02.Assignment02App
```

## 6. Run Tests

```bash
mvn test
```

## 7. Expected Results

- Total students: 10
- Passed students: 7
- Highest scorer: Isha (100)
- Average marks: 65.00
- Student ID 104: Divya
- Student ID 999: Student not found

## 8. Learning Reflection

This assignment improved my understanding of collection processing using Stream API. I learned to calculate aggregate values, use Optional to safely represent missing results, and write concise grade logic using switch expressions. Java text blocks helped me create a readable multiline report.