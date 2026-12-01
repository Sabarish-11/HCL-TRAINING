# Day 15 - Optional & Date/Time

## Overview
This task demonstrates Java Optional patterns and the modern Java Date/Time API.

## Topics Covered

### Optional
- Optional.of(), Optional.ofNullable(), Optional.empty()
- map() and flatMap()
- orElse(), orElseGet(), and orElseThrow()
- Custom exceptions for missing data
- Avoiding null return values
- Appropriate use of Optional in method return types

### Java Date/Time API
- LocalDate, LocalDateTime, and ZonedDateTime
- Period and Duration
- DateTimeFormatter
- IST and UTC conversions

## Hands-on Tasks

### 1. Subscription Calculator
SubscriptionCalculator.java demonstrates:
- Subscription expiry date calculation
- Days remaining calculation
- Grace-period end date calculation
- Grace-period validation
- IST and UTC conversion
- Duration calculation
- Date formatting

### 2. Optional Customer Lookup
The customer lookup example demonstrates:
- Returning Optional<Customer> from lookup methods
- Handling missing customers without returning null
- Using orElseThrow() with CustomerNotFoundException
- Using Optional operations to process customer data

## Requirements
- Java 21
- Apache Maven
- JUnit 5

## Run Tests
mvn test

## Build
mvn package

## Run Application
java -cp target/classes com.hcl.day15.Main

## Verification
The project tests cover subscription calculations, date/time conversions, and Optional customer lookup behavior.