# Day 14 – Java Streams API

## Overview

This project demonstrates Java Streams API concepts through a Sales Analytics application that processes 1,000 sample orders.

## Technologies

- Java 21
- Maven
- JUnit 5
- Java Streams API

## Project Structure

```text
day-14-streams-api/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   └── java/com/hcl/day14/
    │       ├── Main.java
    │       ├── Order.java
    │       ├── OrderItem.java
    │       ├── OrderStatus.java
    │       ├── SalesAnalytics.java
    │       ├── SalesDataGenerator.java
    │       └── StreamOperationsDemo.java
    └── test/
        └── java/com/hcl/day14/
            └── SalesAnalyticsTest.java
```

## Sales Analytics Features

1. Revenue by category using `groupingBy()` and `summingDouble()`.
2. Top three customers by total purchase value.
3. Orders grouped by status.
4. Average basket size.
5. Distinct, sorted, comma-separated product names.
6. Sequential versus parallel stream performance comparison.

## Streams API Concepts Demonstrated

- Stream creation
- `filter()`
- `map()`
- `flatMap()`
- `sorted()`
- `distinct()`
- `limit()`
- `reduce()`
- `collect()`
- `count()`
- `anyMatch()`
- `groupingBy()`
- `partitioningBy()`
- `toMap()`
- `joining()`
- `summarizingDouble()`
- Stream laziness
- Sequential and parallel streams

## Run the Application

From the project directory:

```powershell
mvn package
java -cp target/classes com.hcl.day14.Main
```

## Run Tests

```powershell
mvn test
```

## Test Coverage

JUnit tests verify:

- Revenue calculations by category.
- Top customer ranking.
- Order grouping by status.
- Average basket size.
- Distinct and sorted product names.
- Sequential and parallel execution timing results.

## Key Learning Outcomes

- Use streams to process collections declaratively.
- Use collectors to group and summarize data.
- Understand intermediate and terminal operations.
- Understand lazy evaluation.
- Compare sequential and parallel stream processing.
- Avoid external mutation inside stream pipelines.

## Notes

The revenue-by-category exercise uses `summingDouble()` as required by the task. For production financial calculations, `BigDecimal` is generally preferable for monetary precision.

Parallel stream timings are illustrative and can vary depending on the machine and workload.
