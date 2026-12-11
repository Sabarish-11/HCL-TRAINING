\# Assignment 5 – SQL and Database



**Technology:** MySQL 8.0.41

**Tool:** MySQL Workbench



\## 1. Assignment Overview



This assignment demonstrates relational database design, SQL data manipulation, data retrieval, joins, aggregation, normalization and transaction management.



A Student Course Management Database was designed to maintain student details, course information and student enrollments.



\## 2. Database Details



**Database Name:** `assignment05\_student\_course\_db`



Three relational tables were created:



| Table | Purpose |

|---|---|

| student | Stores student information |

| course | Stores course information |

| enrollment | Connects students and courses and stores enrollment scores |



\## 3. Table Structure



\### Student



\- student\_id – Primary Key

\- student\_name

\- department

\- email – UNIQUE

\- admission\_date



\### Course



\- course\_id – Primary Key

\- course\_name

\- category

\- course\_fee



\### Enrollment



\- enrollment\_id – Primary Key

\- student\_id – Foreign Key

\- course\_id – Foreign Key

\- enrollment\_date

\- score

\- status



\## 4. Relationships



The Student and Course tables have a many-to-many relationship.



The Enrollment table acts as a junction table between them.



Relationships:



\- One student can have multiple enrollments.

\- One course can have multiple enrollments.

\- Each enrollment belongs to one student and one course.



The database uses primary keys, foreign keys, UNIQUE constraints, CHECK constraints and InnoDB.



\## 5. Sample Data



| Table | Records |

|---|---:|

| Student | 10 |

| Course | 5 |

| Enrollment | 15 |

| Total | 30 |



\## 6. SQL Concepts Implemented



\### Data Filtering



\- WHERE – Filters students by department.

\- IN – Retrieves students from selected departments.

\- BETWEEN – Filters courses within a fee range.

\- LIKE – Searches student names using patterns.



\### Joins



\- INNER JOIN – Displays students and their enrolled courses.

\- LEFT JOIN – Displays all students, including those without enrollments.



\### Aggregate Functions and Grouping



\- GROUP BY – Groups enrollments by course.

\- COUNT() – Calculates the number of enrollments.

\- AVG() – Calculates average student scores.

\- HAVING – Filters course groups based on enrollment count.



\### Course-wise Performance Report



| Course | Enrollments | Average Score |

|---|---:|---:|

| Java Programming | 5 | 86.80 |

| SQL Database Management | 4 | 85.25 |

| Python Programming | 3 | 83.33 |

| Web Development | 2 | 81.50 |

| Cloud Computing | 1 | 95.00 |



\## 7. Database Normalization



Normalization is the process of organizing database tables to reduce data duplication and improve data integrity.



\### First Normal Form (1NF)



Each column contains atomic values, and there are no repeating groups.



In our database, student details, course details and enrollment details are stored in separate columns.



\### Second Normal Form (2NF)



A table must satisfy 1NF and every non-key attribute must depend on the whole of each candidate key, not just part of a composite key.



Our Enrollment table stores information about a complete student-course enrollment rather than repeating student or course details.



\### Third Normal Form (3NF)



A table must satisfy 2NF and have no transitive dependencies of non-key attributes on candidate keys.



Student-specific information is stored in Student, course-specific information in Course, and enrollment-specific information in Enrollment.



This separation reduces unnecessary duplication and update anomalies.



\## 8. Transaction Management



Transactions were demonstrated using a separate test database:



`assignment05\_transaction\_test\_db`



The test table was created using the InnoDB storage engine.



\### COMMIT Demonstration



\- Started a transaction.

\- Inserted a test record.

\- Executed COMMIT.

\- Verified that the inserted record was permanently saved.



\### ROLLBACK Demonstration



\- Started another transaction.

\- Updated an existing record.

\- Deleted a committed record.

\- Inserted a temporary record.

\- Executed ROLLBACK.

\- Verified that all uncommitted changes were reversed.



The final result retained the original baseline record and the previously committed record.



\### ACID Properties



| Property | Explanation |

|---|---|

| Atomicity | A transaction is completed entirely or rolled back. |

| Consistency | Database constraints and rules remain valid. |

| Isolation | Concurrent transactions are controlled to prevent improper interference. |

| Durability | Committed changes are preserved. |



\## 9. SQL Files



| File | Purpose |

|---|---|

| schema.sql | Creates the database and three tables |

| seed.sql | Inserts sample student, course and enrollment records |

| queries.sql | Contains filtering, JOIN, grouping and aggregation queries |

| transactions.sql | Demonstrates COMMIT and ROLLBACK |



\## 10. Execution Order



1\. Execute `schema.sql`.

2\. Execute `seed.sql` once.

3\. Execute `queries.sql`.

4\. Execute `transactions.sql`.



\## 11. Evidence



The evidence folder contains:



\- EER database schema diagram.

\- SQL query execution results.

\- Transaction execution results.



\## 12. Conclusion



Assignment 5 was implemented using MySQL 8.0.41.



The database successfully demonstrates relational database design, primary and foreign keys, data insertion, filtering, joins, aggregate functions, normalization and transaction management using COMMIT and ROLLBACK.
