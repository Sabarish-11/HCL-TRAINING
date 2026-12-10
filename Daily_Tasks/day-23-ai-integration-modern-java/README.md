# Day 23 - AI Integration (Modern Java + SQL)

## Objective
Use GitHub Copilot to generate Java Stream pipelines and SQL reports, then validate every result against known test data.

## Java Exercises

### Exercise 1: Product Quantity Report
Flatten order items and calculate the total quantity sold for each product.

Validation:
- Use flatMap to process items across orders.
- Group by product name.
- Sum quantities.
- Do not modify external mutable collections inside the stream.

### Exercise 2: Customer Revenue Report
Calculate total revenue for each customer.

Validation:
- Group orders by customer ID.
- Calculate item subtotals.
- Use BigDecimal for monetary calculations.
- Avoid double conversion and incorrect collectors.

### Exercise 3: High-Value Delivered Orders
Find delivered orders whose total value exceeds a specified threshold.

Validation:
- Filter by DELIVERED status.
- Calculate each order total using BigDecimal.
- Apply the threshold correctly.
- Sort by total value in descending order.
- Keep the pipeline readable.

## AI Validation Process
For each exercise:
1. Write a clear requirement.
2. Ask GitHub Copilot to generate a Stream pipeline.
3. Review the generated code.
4. Test it against known input data.
5. Compare actual and expected results.
6. Record AI mistakes and corrected implementations.

## SQL Exercises
Generate three SQL reports using the existing Day 20 practice dataset.
Validate joins, aggregations, GROUP BY, WHERE, HAVING and expected row counts.

## Evidence
Store screenshots of Copilot prompts, generated code, validation results and SQL execution in the evidence directory.

## Deliverable
An AI validation log containing the original AI output, identified issues, corrections and test results.
