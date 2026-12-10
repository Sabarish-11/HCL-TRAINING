\# Assessment 2 – Java Programming and SQL



\*\*Assessment Title:\*\* Modern Java Programming, Database Connectivity and SQL Implementation



\*\*Total Marks:\*\* 100  

\*\*Question 1:\*\* Java Application Development – 50 Marks  

\*\*Question 2:\*\* SQL Database Application Development – 50 Marks



\---



\## Technologies Used



| Technology | Version |

|---|---|

| Java | 21 LTS |

| Maven | 3.10.0 |

| JUnit | 5.11.4 |

| MySQL Server | 8.0.41 |

| MySQL Workbench | 8.0 |



\---



\# Question 1 – Student Performance Analytics and Management System



\*\*Folder:\*\* `question-1-java/`



\## Implementation



Developed a Java application using an immutable `Student` record.



\### Student attributes



\- Student ID

\- Student Name

\- Department

\- Semester

\- Marks in three subjects



\### Functionalities implemented



1\. Added 10 student records.

2\. Displayed all student details.

3\. Filtered students scoring above 75% using Predicate and Streams.

4\. Calculated average marks using `mapToDouble()` and `average()`.

5\. Identified the highest-scoring student using `max()`.

6\. Grouped students by department using `Collectors.groupingBy()`.

7\. Sorted students by total marks using Comparator.

8\. Used Optional for student lookup and topper identification.

9\. Generated a department-wise performance report.

10\. Implemented asynchronous report generation using `CompletableFuture`.

11\. Used immutable collections to protect student records and department results.



\### Java source files



\- `Student.java`

\- `StudentPerformanceAnalytics.java`

\- `StudentPerformanceApplication.java`



\### Testing



JUnit 5 tests verify:



\- Student record count.

\- Filtering above 75%.

\- Overall average calculation.

\- Highest-scoring student.

\- Optional student lookup.

\- Department grouping.

\- Sorting by total marks.

\- Immutable collections.

\- Asynchronous department report.

\- Duplicate student ID validation.



\*\*Test Results:\*\*



\- Tests run: 10

\- Failures: 0

\- Errors: 0

\- Skipped: 0

\- Build: SUCCESS



\### Run the Java application



Open PowerShell inside `question-1-java` and execute:



```powershell

mvn test

java -cp target\\classes com.hcl.assessment.StudentPerformanceApplication

```



\---



\# Question 2 – Online Course Enrollment and Analytics Management System



\*\*Folder:\*\* `question-2-sql/`



\*\*Database:\*\* MySQL 8.0.41



\## Database tables



Four tables were created:



1\. `student`

2\. `course`

3\. `enrollment`

4\. `payment`



\### Database constraints and indexing



\- Primary keys

\- Foreign keys

\- UNIQUE constraints

\- CHECK constraints

\- AUTO\_INCREMENT

\- InnoDB storage engine

\- Student enrollment search index



\## Sample data



| Table | Records inserted |

|---|---:|

| Student | 10 |

| Course | 5 |

| Enrollment | 15 |

| Payment | 15 |

| \*\*Total\*\* | \*\*45\*\* |



\## SQL tasks implemented



1\. Retrieve students from a particular department using WHERE.

2\. Display courses with fees between ₹5,000 and ₹20,000 using BETWEEN.

3\. Retrieve students enrolled in multiple courses using INNER JOIN.

4\. Display all students, including students without enrollment, using LEFT JOIN.

5\. Generate a course-wise enrollment report using GROUP BY and COUNT().

6\. Display courses having more than three enrollments using HAVING.

7\. Calculate successful payment revenue using SUM().

8\. Create a VIEW displaying student name, course name, enrollment date and payment status.

9\. Create and verify an INDEX for student enrollment search.

10\. Inspect the query execution plan using EXPLAIN.

11\. Demonstrate transactions using COMMIT and ROLLBACK.

12\. Identify students who enrolled but have not completed payment.



\## Expected and verified database results



\- Total students: 10

\- Total courses: 5

\- Total enrollments: 15

\- Total payment records: 15

\- Students enrolled in multiple courses: 6

\- Course-wise enrollment report: 5 rows

\- Courses having more than three enrollments: Java Programming

\- Successful payment revenue: ₹106,000.00

\- Enrollments with non-successful payments: 6



The transaction demonstration successfully committed an INSERT and UPDATE, rolled back a DELETE, and cleaned up the temporary test record. The final student count was 10.



\## SQL files



| File | Purpose |

|---|---|

| `schema.sql` | Creates all four tables and constraints |

| `seed.sql` | Inserts sample data |

| `queries.sql` | Contains assessment queries, view and index verification |

| `transactions.sql` | Demonstrates COMMIT and ROLLBACK |



\### Database setup



1\. Open MySQL Workbench.

2\. Create the database `assessment2\_course\_enrollment`.

3\. Execute `schema.sql`.

4\. Execute `seed.sql` once.

5\. Execute `queries.sql`.

6\. Execute `transactions.sql`.



\---



\# Evidence



All assessment screenshots are stored in:



`evidence/`



Evidence includes:



\- `question-1-application-output.png`

\- `question-1-junit-test-results.png`

\- `question-2-seed-insert-results.png`

\- `question-2-transaction-commit-rollback.png`



\---



\# Final Assessment Summary



\*\*Question 1 – Java:\*\* Implemented and verified with 10 passing JUnit tests.



\*\*Question 2 – SQL:\*\* Database schema, sample data, joins, filtering, aggregations, view, index, unpaid-payment report and transaction demonstrations implemented and executed.



\*\*Assessment Total:\*\* 100 Marks



\*\*Status:\*\* Both assessment questions implemented and tested.

