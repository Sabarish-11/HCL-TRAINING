# Day 18 — Relational Database Concepts

## 1. Overview

**Module:** 5\
**Week:** 3\
**Sprint:** 2\
**Topic:** Relational Database Concepts

This daily task covers relational database fundamentals, relationships, normalization, and the selection of relational and NoSQL databases.

## 2. Learning objectives

- Understand relational database tables and relationships.
- Identify primary keys, candidate keys, and foreign keys.
- Understand one-to-one, one-to-many, and many-to-many relationships.
- Apply normalization from First Normal Form (1NF) through Third Normal Form (3NF).
- Understand insertion, update, and deletion anomalies.
- Compare RDBMS and NoSQL databases and their use cases.

## 3. Normalisation workshop

The college registration exercise demonstrates how a flat registration table can be decomposed into a normalized relational design.

**Data note:** The sample college registration records are illustrative practice data created for this exercise. They were not supplied by HCL.

The normalization worksheet documents:

1. The original flat registration data.
2. Functional dependencies and the composite candidate key.
3. First Normal Form (1NF).
4. Second Normal Form (2NF).
5. Third Normal Form (3NF).
6. Primary keys, candidate keys, and foreign keys.
7. Relationship cardinalities and database anomalies.
8. RDBMS versus NoSQL use cases.

### Final normalized tables

| Table | Primary key | Purpose |
|---|---|---|
| STUDENT | StudentID | Stores student details |
| FACULTY | FacultyID | Stores faculty details |
| COURSE | CourseID | Stores course and assigned faculty details |
| REGISTRATION | StudentID + CourseID | Stores student course registrations |

The final design is in 3NF under the assumptions documented in the normalization worksheet.

## 4. Normalized ER diagram

The ER diagram represents the four normalized tables and their relationships:

- STUDENT to REGISTRATION: 1:N
- COURSE to REGISTRATION: 1:N
- FACULTY to COURSE: 1:N
- STUDENT to COURSE: M:N, resolved through REGISTRATION.

Refer to `er-diagram.md` for the entity definitions, keys, Mermaid diagram, and relationship details.

## 5. Kanban project ER diagram

The separate project ER diagram is based on the official JFS-28 project entry in `PROJECT LIST & RUBRICS(3).xlsx`.

**Project:** Project & Task Management (Kanban)\
**Project ID:** JFS-28\
**Domain:** Productivity\
**Roles:** Admin, Project Manager, Member

### Official Core DB Entities

The project catalog specifies these 10 core entities:

1. project
2. project_member
3. task
4. subtask
5. label
6. sprint
7. comment
8. time_log
9. activity
10. app_user

### Proposed relationships

The ER diagram documents proposed relationships and cardinalities based on the project's functional requirements.

The project catalog provides the core entity names and functional requirements; it does not explicitly define every database relationship, cardinality, or column.

The diagram includes project membership, task assignment, subtasks, labels, sprints, comments, time logs, and activity tracking.

Refer to `project-er-diagram.md` for the Mermaid diagram, relationship explanations, functional requirement mapping, and design assumptions.

## 6. Deliverables

| Deliverable | File |
|---|---|
| Normalization worksheet | `normalization-worksheet.md` |
| Normalized college registration ER diagram | `er-diagram.md` |
| Kanban project ER diagram | `project-er-diagram.md` |
| College registration practice workbook | `day-18-college-registration-normalization.xlsx` |

## 7. Evidence

The `evidence` folder contains:

- `day-18-normalized-er-diagram.png` — rendered college registration ER diagram.
- `day-18-project-er-diagram.png` — rendered Kanban project ER diagram.
- `day-18-readme-part-1.png` — README evidence.
- `day-18-readme-part-2.png` — README evidence.
- `day-18-readme-part-3.png` — README evidence.
- `day-18-readme-part-4.png` — README evidence.
- `day-18-readme-part-5.png` — README evidence.
- `day-18-readme-part-6.png` — README evidence.

## 8. Completion status

**Day 18 Daily Task — Part A**

The following work is documented:

- Relational database concepts and learning objectives.
- College registration normalization from 1NF through 3NF.
- Normalized college registration ER diagram.
- Kanban project ER diagram using the 10 official Core DB Entities.
- Proposed project relationships and documented design assumptions.
- Supporting practice workbook and diagram screenshots.

**Note:** The Kanban project ER diagram is a database design exercise for Part A. Implementation of the main Kanban project is a separate Part B task.

## 9. Git commit message

`day-18: relational-database-concepts`
