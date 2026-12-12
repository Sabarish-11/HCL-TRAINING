# Assessment 2 - Online Course Enrollment and Analytics Management System

**Assessment:** SQL Database Application Development

**Total Marks:** 50

**Database:** MySQL 8.0.41

## 1. Project Overview

Developed an Online Course Enrollment and Analytics Management System to manage student details, courses, enrollments and payment information using MySQL.

## 2. Technologies Used

- MySQL Server 8.0.41
- MySQL Workbench
- SQL
- InnoDB Storage Engine

## 3. Database Details

Database name: assessment2_course_enrollment

Created four relational tables:

| Table | Purpose |
|---|---|
| student | Stores student information |
| course | Stores course information and fees |
| enrollment | Stores student course registrations |
| payment | Stores enrollment payment information |

## 4. Database Constraints

Implemented:

- Primary key constraints
- Foreign key constraints
- UNIQUE constraints
- CHECK constraints
- AUTO_INCREMENT
- NOT NULL constraints
- Student enrollment search index

## 5. Sample Data

| Table | Records |
|---|---:|
| Student | 10 |
| Course | 5 |
| Enrollment | 15 |
| Payment | 15 |
| Total | 45 |

## 6. SQL Tasks Implemented

1. Retrieve students from a particular department using WHERE.
2. Display courses with fees between Rs. 5,000 and Rs. 20,000 using BETWEEN.
3. Retrieve students enrolled in multiple courses using INNER JOIN.
4. Display all students, including students without enrollment, using LEFT JOIN.
5. Generate course-wise enrollment reports using GROUP BY and COUNT().
6. Display courses having more than three enrollments using HAVING.
7. Calculate total revenue from successful payments using SUM().
8. Create a VIEW showing student name, course name, enrollment date and payment status.
9. Create an INDEX to improve student enrollment search performance.
10. Verify the index and inspect its execution plan using EXPLAIN.
11. Demonstrate transactions using COMMIT and ROLLBACK.
12. Identify students whose payments have not been completed.

## 7. SQL Files

The question folder contains four SQL scripts:

| File | Purpose |
|---|---|
| schema.sql | Creates all four tables and constraints |
| seed.sql | Inserts sample data |
| queries.sql | Contains retrieval and analytics queries |
| transactions.sql | Demonstrates transaction operations |

## 8. Database Execution Order

1. Create the database assessment2_course_enrollment.
2. Select the database using USE.
3. Execute schema.sql.
4. Execute seed.sql once.
5. Execute queries.sql.
6. Execute transactions.sql.

## 9. Validation Results

- All four tables were created successfully.
- All 45 sample records were inserted successfully.
- SQL queries executed successfully in MySQL Workbench.
- Course-wise enrollment report returned five courses.
- Java Programming was identified as the course with more than three enrollments.
- Successful payment revenue was Rs. 106,000.00.
- The student-course-payment view was created and queried.
- The enrollment search index was created and verified.
- COMMIT and ROLLBACK operations were demonstrated successfully.
- Final student count after transaction cleanup was 10.

## 10. Evidence

The evidence folder contains:

- question-2-seed-insert-results.png
- question-2-transaction-commit-rollback.png

## 11. Conclusion

The Online Course Enrollment and Analytics Management System was implemented using MySQL 8.0.41. The database supports student registration, course enrollment, payment management, reporting, indexing and transaction management.
