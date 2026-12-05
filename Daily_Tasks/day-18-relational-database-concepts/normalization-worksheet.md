# Day 18 — Relational Database Concepts
## Normalisation Workshop: College Registrations

> **Data note:** The college registration records below are illustrative practice data created for this exercise. They were not supplied by HCL.

## 1. Problem statement

The original `college_registrations` spreadsheet stores student, course, faculty, fee, and registration information in one flat table.

This design can cause duplicated data and insertion, update, and deletion anomalies. The goal is to transform it into Third Normal Form (3NF).

## 2. Sample flat data

| StudentID | StudentName | CourseID | CourseName | FacultyID | FacultyName | CourseFee | RegistrationDate |
|---|---|---|---|---|---|---:|---|
| S101 | Ananya | C101 | Java | F201 | Meera | 5000 | 2026-12-01 |
| S101 | Ananya | C102 | SQL | F202 | Ravi | 3000 | 2026-12-02 |
| S102 | Bharat | C101 | Java | F201 | Meera | 5000 | 2026-12-01 |
| S103 | Charan | C103 | Python | F203 | Neha | 4500 | 2026-12-03 |
| S102 | Bharat | C102 | SQL | F202 | Ravi | 3000 | 2026-12-04 |

### Assumptions

1. Each student has a unique `StudentID`.
2. Each course has a unique `CourseID`.
3. Each faculty member has a unique `FacultyID`.
4. Each course is assigned one faculty member in this simplified exercise.
5. A student can register for a course only once in this example.
6. The course fee is determined by the course, not by the student.
7. Registration date is specific to a student's registration for a course.

## 3. Functional dependencies

A functional dependency means that one attribute (or a set of attributes) determines another attribute.

The dependencies in this example are:

- `StudentID → StudentName`
- `CourseID → CourseName, FacultyID, CourseFee`
- `FacultyID → FacultyName`
- `(StudentID, CourseID) → RegistrationDate`

The candidate key of the original registration relation is:

`(StudentID, CourseID)`

This composite key identifies one registration under the assumptions above.

## 4. First Normal Form (1NF)

A relation is in 1NF when:

- Each column contains atomic (single) values.
- There are no repeating groups or multi-valued cells.
- Each row can be uniquely identified.

The sample flat table has one student and one course per row. Its values are atomic, and the composite key is `(StudentID, CourseID)`.

Therefore, the sample table satisfies 1NF.

However, student and course details repeat across registration rows. 1NF alone does not remove partial or transitive dependencies.

## 5. Second Normal Form (2NF)

A relation is in 2NF when:

- It is already in 1NF.
- Every non-key attribute depends on the whole candidate key, not just part of a composite key.

In the original table:

- `StudentID → StudentName` is a partial dependency because StudentName depends only on part of the composite key.
- `CourseID → CourseName, FacultyID, FacultyName, CourseFee` also depends only on part of the composite key.

To remove these partial dependencies, decompose the table into:

### STUDENT

| StudentID (PK) | StudentName |
|---|---|
| S101 | Ananya |
| S102 | Bharat |
| S103 | Charan |

### COURSE_2NF

| CourseID (PK) | CourseName | FacultyID | FacultyName | CourseFee |
|---|---|---|---|---:|
| C101 | Java | F201 | Meera | 5000 |
| C102 | SQL | F202 | Ravi | 3000 |
| C103 | Python | F203 | Neha | 4500 |

### REGISTRATION

| StudentID (PK, FK) | CourseID (PK, FK) | RegistrationDate |
|---|---|---|
| S101 | C101 | 2026-12-01 |
| S101 | C102 | 2026-12-02 |
| S102 | C101 | 2026-12-01 |
| S103 | C103 | 2026-12-03 |
| S102 | C102 | 2026-12-04 |

The `REGISTRATION` table uses a composite primary key `(StudentID, CourseID)`. Both columns are foreign keys.

The student and course details now depend on their respective complete primary keys. However, COURSE_2NF still contains a transitive dependency.

## 6. Third Normal Form (3NF)

A relation is in 3NF when:

- It is already in 2NF.
- No non-key attribute depends transitively on a candidate key through another non-key attribute.

In `COURSE_2NF`:

- `CourseID → FacultyID`
- `FacultyID → FacultyName`

Therefore, `CourseID → FacultyName` is a transitive dependency.

To remove it, move faculty details into a separate table.

### STUDENT

| StudentID (PK) | StudentName |
|---|---|
| S101 | Ananya |
| S102 | Bharat |
| S103 | Charan |

### FACULTY

| FacultyID (PK) | FacultyName |
|---|---|
| F201 | Meera |
| F202 | Ravi |
| F203 | Neha |

### COURSE

| CourseID (PK) | CourseName | FacultyID (FK) | CourseFee |
|---|---|---|---:|
| C101 | Java | F201 | 5000 |
| C102 | SQL | F202 | 3000 |
| C103 | Python | F203 | 4500 |

### REGISTRATION

| StudentID (PK, FK) | CourseID (PK, FK) | RegistrationDate |
|---|---|---|
| S101 | C101 | 2026-12-01 |
| S101 | C102 | 2026-12-02 |
| S102 | C101 | 2026-12-01 |
| S103 | C103 | 2026-12-03 |
| S102 | C102 | 2026-12-04 |

The resulting design is in 3NF under the stated assumptions:

- Student name depends on StudentID.
- Faculty name depends on FacultyID.
- Course name, faculty assignment, and course fee depend on CourseID.
- Registration date depends on the complete `(StudentID, CourseID)` key.

## 7. Primary keys, candidate keys, and foreign keys

| Table | Primary key | Candidate key(s) | Foreign key(s) |
|---|---|---|---|
| STUDENT | StudentID | StudentID | None |
| FACULTY | FacultyID | FacultyID | None |
| COURSE | CourseID | CourseID | FacultyID references FACULTY |
| REGISTRATION | StudentID + CourseID | StudentID + CourseID | StudentID references STUDENT; CourseID references COURSE |

A candidate key is a minimal attribute set that uniquely identifies a row. The primary key is the candidate key selected as the main identifier.

## 8. Relationships and cardinalities

- One student can have many registrations: STUDENT 1:N REGISTRATION.
- One course can have many registrations: COURSE 1:N REGISTRATION.
- One faculty member can teach many courses: FACULTY 1:N COURSE.
- Students and courses have a many-to-many relationship, resolved through REGISTRATION.

REGISTRATION is the junction table that resolves the many-to-many relationship.

## 9. Anomalies in the original flat table

### Update anomaly

If faculty member Meera changes her name, every Java registration row containing her name must be updated. Missing one row creates inconsistent data.

### Insertion anomaly

A new faculty member or course cannot conveniently be stored without also creating a student registration if the table requires a complete registration row.

### Deletion anomaly

Deleting the only registration for a course could also remove the only stored copy of that course's and faculty member's details.

The decomposed design reduces these problems by storing each fact in its appropriate table.

## 10. RDBMS versus NoSQL

| Consideration | RDBMS | NoSQL |
|---|---|---|
| Data model | Tables and relationships | Document, key-value, graph, or wide-column models |
| Schema | Usually predefined and structured | Often flexible or model-dependent |
| Relationships | Foreign keys and joins | Often embedded or handled through application logic |
| Transactions | Strong relational transaction support | Varies by database and data model |
| Suitable examples | Banking, registrations, inventory, payroll | Flexible event data, content, large-scale distributed workloads |

### When to choose an RDBMS

An RDBMS is appropriate for college registration because students, courses, faculty, and registrations have structured relationships and require data consistency.

A NoSQL database may be appropriate when an application needs flexible document structures, high-volume distributed workloads, or data access patterns that do not depend heavily on relational joins.

The choice should depend on consistency, query patterns, relationships, scale, and operational requirements.

## 11. Final conclusion

The original flat registration table was decomposed into four relations:

1. STUDENT
2. FACULTY
3. COURSE
4. REGISTRATION

The final design satisfies 3NF under the assumptions stated in this worksheet. It uses justified primary keys, candidate keys, foreign keys, and a junction table to represent the many-to-many student-course relationship.