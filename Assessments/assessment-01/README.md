\# Assessment 1 - Student Performance Analytics System



\*\*Assessment:\*\* Java Application Development



\*\*Total Marks:\*\* 50



\*\*Language:\*\* Java 21



\## 1. Project Overview



Developed a Student Performance Analytics and Management System using modern Java features.



The application maintains student academic records and generates performance reports using Java functional programming and the Streams API.



\## 2. Technologies Used



\- Java 21

\- Maven 3.10.0

\- JUnit 5

\- Java Records

\- Streams API

\- Lambda Expressions

\- Predicate

\- Optional and OptionalDouble

\- Comparator

\- Collectors

\- CompletableFuture



\## 3. Student Class



Created an immutable Student record containing:



\- Student ID

\- Student Name

\- Department

\- Semester

\- Marks in three subjects



Implemented methods to calculate total marks, average marks and percentage.



\## 4. Functionalities Implemented



1\. Added 10 student records.

2\. Displayed all student details.

3\. Filtered students scoring above 75% using Predicate and Streams.

4\. Calculated average marks using mapToDouble() and average().

5\. Identified the highest-scoring student using max().

6\. Grouped students by department using Collectors.groupingBy().

7\. Sorted students by total marks using Comparator.

8\. Used Optional for student lookup and topper identification.

9\. Generated department-wise performance reports.

10\. Used CompletableFuture for asynchronous report generation.

11\. Used immutable collections to protect student data.



\## 5. Project Structure



```text

assessment-01/

|-- README.md

|-- question/

|   |-- pom.xml

|   |-- src/

|       |-- main/java/com/hcl/assessment/

|       |   |-- Student.java

|       |   |-- StudentPerformanceAnalytics.java

|       |   |-- StudentPerformanceApplication.java

|       |

|       |-- test/java/com/hcl/assessment/

|           |-- StudentPerformanceAnalyticsTest.java

|

|-- evidence/

&#x20;   |-- question-1-application-output.png

&#x20;   |-- question-1-junit-test-results.png

```



\## 6. Testing



JUnit 5 tests were executed using Maven.



\*\*Test Results:\*\*



| Description | Result |

|---|---:|

| Tests executed | 10 |

| Failures | 0 |

| Errors | 0 |

| Skipped | 0 |

| Build status | SUCCESS |



\## 7. How to Run



Open PowerShell inside the question directory.



Execute:



```powershell

mvn test

```



To run the application:



```powershell

java -cp target\\classes com.hcl.assessment.StudentPerformanceApplication

```



\## 8. Evidence



The evidence folder contains:



\- Student application console output.

\- JUnit test execution results.



\## 9. Conclusion



The Student Performance Analytics System was implemented using Java 21 and modern Java programming features.



All 10 JUnit test cases passed successfully with zero failures and zero errors.
