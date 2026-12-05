# Day 18 — Kanban Project ER Diagram

## 1. Official project details

- Project ID: JFS-28
- Project name: Project & Task Management (Kanban)
- Domain: Productivity
- Level: Moderate
- User roles: Admin, Project Manager, Member

**Source:** PROJECT LIST & RUBRICS(3).xlsx — Project Catalog.

## 2. Official Core DB Entities

The official JFS-28 project entry specifies these 10 entities:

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

These entity names are taken directly from the project catalog.

## 3. Proposed relationships and cardinalities

The project catalog provides the entities and functional requirements but does not explicitly define all database relationships or cardinalities.

The following relationships are proposed based on the project requirements.

| Relationship | Proposed cardinality | Explanation |
|---|---|---|
| project — project_member | 1:N | A project can have multiple members. |
| app_user — project_member | 1:N | A user can join multiple projects. |
| project — task | 1:N | A project contains multiple tasks. |
| app_user — task | 1:N | A user can be assigned multiple tasks. A task may be unassigned. |
| task — subtask | 1:N | A task can contain multiple subtasks. |
| task — label | M:N | A task can have multiple labels, and a label can be reused across tasks. |
| project — sprint | 1:N | A project can have multiple sprints. |
| sprint — task | 1:N | A sprint can contain multiple tasks. A task may not belong to a sprint. |
| task — comment | 1:N | A task can have multiple comments. |
| app_user — comment | 1:N | A user can write multiple comments. |
| task — time_log | 1:N | A task can have multiple time-log entries. |
| app_user — time_log | 1:N | A user can create multiple time-log entries. |
| project — activity | 1:N | A project can have multiple activity records. |
| app_user — activity | 1:N | A user can perform multiple recorded activities. |
| task — activity | 1:N, optional task reference | An activity may relate to a particular task. |

## 4. Entity Relationship Diagram

The diagram below represents the 10 official core entities and the proposed relationships.

```mermaid
erDiagram
    PROJECT ||--o{ PROJECT_MEMBER : has
    APP_USER ||--o{ PROJECT_MEMBER : joins

    PROJECT ||--o{ TASK : contains
    APP_USER o|--o{ TASK : assigned_to

    TASK ||--o{ SUBTASK : contains
    TASK }o--o{ LABEL : uses

    PROJECT ||--o{ SPRINT : has
    SPRINT o|--o{ TASK : includes

    TASK ||--o{ COMMENT : has
    APP_USER ||--o{ COMMENT : writes

    TASK ||--o{ TIME_LOG : has
    APP_USER ||--o{ TIME_LOG : records

    PROJECT ||--o{ ACTIVITY : has
    APP_USER ||--o{ ACTIVITY : performs
    TASK o|--o{ ACTIVITY : relates_to
```

## 5. Explanation of relationships

### Project and membership

- One project can have multiple project members.
- One user can participate in multiple projects.
- project_member connects project and app_user.
- The proposed relational implementation uses project_id and user_id as a composite primary key.

### Project and tasks

- A project contains multiple tasks.
- A task belongs to a project.
- A task can have an optional assignee.
- The proposed design assumes at most one assignee per task.

### Tasks, subtasks and labels

- A task can contain multiple subtasks.
- Tasks and labels have a many-to-many relationship.
- A relational implementation requires a junction table such as task_label to implement this many-to-many relationship.
- task_label is an implementation junction table, not an additional entity in the official list of 10 core entities.

### Sprints

- A project can contain multiple sprints.
- A sprint can include multiple tasks.
- The proposed design assumes a task belongs to at most one sprint at a time.

### Comments and time logs

- A task can have multiple comments and time-log records.
- Each comment records its author.
- Each time-log record identifies the user who logged the time.

### Activity

- A project can have multiple activity records.
- Each activity records the user who performed the action.
- An activity may optionally refer to a task.

## 6. Connection to functional requirements

| Requirement | Related entities |
|---|---|
| FR1. PM can create project and invite members | project, project_member, app_user |
| FR2. Member can create tasks and sub-tasks | task, subtask, app_user |
| FR3. Member can move task across board columns | task |
| FR4. PM can create sprints and add tasks | sprint, task, project |
| FR5. Member can log time on tasks | time_log, task, app_user |
| FR6. System records activity for every change | activity, app_user, project, task |
| FR7. Members can comment and mention | comment, task, app_user |
| FR8. PM can view burndown per sprint | sprint, task |

## 7. Project-specific non-functional requirements

The project catalog specifies these non-functional requirements:

- NFR-P1: Only project members access project data.
- NFR-P2: Board update reflects within 2 seconds using polling.
- NFR-P3: Optimistic locking on task edits.
- NFR-P4: Keyboard-accessible drag-and-drop alternative.

These requirements influence implementation, security, concurrency and user-interface design. They are not additional core database entities.

## 8. Design assumptions and limitations

1. The 10 entity names are official project-catalog information.
2. The relationships and cardinalities in this document are proposed design decisions.
3. The source workbook does not specify complete table columns, primary keys, foreign keys or SQL data types.
4. One optional assignee per task is assumed.
5. A task belongs to at most one sprint at a time in this proposed design.
6. Multiple labels per task are supported using a junction table in the relational implementation.
7. Exact constraints, indexes and column definitions must be finalized during database implementation.

## 9. Day 18 deliverable checklist

- [x] Official JFS-28 project identified.
- [x] All 10 official Core DB Entities included.
- [x] Proposed relationships documented.
- [x] Proposed cardinalities documented.
- [x] ER diagram drafted.
- [x] Functional requirements mapped to entities.
- [x] Non-functional requirements documented.
- [x] Design assumptions distinguished from official requirements.
- [x] Verify diagram in Markdown Preview.
- [x] Capture diagram evidence.