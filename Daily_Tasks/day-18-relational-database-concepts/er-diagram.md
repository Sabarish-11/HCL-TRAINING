# Day 18 — Normalized College Registration ER Diagram

## 1. Purpose

This ER diagram represents the normalized college registration database produced by the Day 18 normalization workshop.

The design contains four tables: STUDENT, FACULTY, COURSE, and REGISTRATION.

## 2. Entity definitions

### STUDENT

| Attribute | Key |
|---|---|
| StudentID | Primary Key |
| StudentName | |

### FACULTY

| Attribute | Key |
|---|---|
| FacultyID | Primary Key |
| FacultyName | |

### COURSE

| Attribute | Key |
|---|---|
| CourseID | Primary Key |
| CourseName | |
| FacultyID | Foreign Key |
| CourseFee | |

### REGISTRATION

| Attribute | Key |
|---|---|
| StudentID | Composite Primary Key, Foreign Key |
| CourseID | Composite Primary Key, Foreign Key |
| RegistrationDate | |

## 3. ER diagram

```mermaid
erDiagram
    STUDENT ||--o{ REGISTRATION : makes
    COURSE ||--o{ REGISTRATION : has
    FACULTY ||--o{ COURSE : teaches

    STUDENT {
        string StudentID PK
        string StudentName
    }

    FACULTY {
        string FacultyID PK
        string FacultyName
    }

    COURSE {
        string CourseID PK
        string CourseName
        string FacultyID FK
        decimal CourseFee
    }

    REGISTRATION {
        string StudentID PK, FK
        string CourseID PK, FK
        date RegistrationDate
    }
```

## 4. Relationship cardinalities

- One student can have many registrations (1:N).
- One course can have many registrations (1:N).
- One faculty member can teach many courses (1:N).
- Students and courses have a many-to-many relationship (M:N), resolved through REGISTRATION.

Each registration belongs to exactly one student and one course. Each course is assigned one faculty member under the assumptions in the normalization worksheet.

## 5. Design notes

- Every entity has a primary key.
- Foreign keys connect the related tables.
- REGISTRATION uses a composite primary key (StudentID, CourseID).
- Faculty details are stored separately to remove the transitive dependency from COURSE.
- The design is in Third Normal Form (3NF) under the assumptions in the normalization worksheet.

## 6. Conclusion

The ER diagram represents the final normalized college registration schema. It separates student, faculty, course, and registration information into four related tables.