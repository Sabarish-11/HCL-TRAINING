\# AI Usage and Validation Log



\## Day 23 â€” AI Integration (Modern Java + SQL)



\*\*Project:\*\* Kanban Application  

\*\*AI assistant:\*\* GitHub Copilot  

\*\*Java:\*\* Java Streams API  

\*\*Database:\*\* PostgreSQL  

\*\*SQL tool:\*\* pgAdmin 4  



\*\*Objective:\*\* Use AI assistance to review Java Stream implementations and SQL queries, identify logic errors, apply corrections, and validate the results against test cases and actual database records.



\---



\## 1. Java Stream Corrections



\### Correction 1 â€” Handling duplicate keys with `Collectors.toMap()`



\*\*Requirement:\*\* Count the number of users for each username, including duplicate usernames.



\*\*Flawed implementation reviewed with Copilot:\*\*



```java

public Map<String, Long> countUsersByUsername() {

&#x20;   return users.stream()

&#x20;           .collect(Collectors.toMap(

&#x20;                   AppUser::getUsername,

&#x20;                   user -> 1L

&#x20;           ));

}

```



\*\*Problem identified:\*\*



The two-argument `Collectors.toMap()` does not provide a merge function. When two users have the same username, it throws an `IllegalStateException` instead of combining their values.



\*\*Corrected implementation:\*\*



```java

public Map<String, Long> countUsersByUsername() {

&#x20;   return users.stream()

&#x20;           .collect(Collectors.groupingBy(

&#x20;                   AppUser::getUsername,

&#x20;                   Collectors.counting()

&#x20;           ));

}

```



\*\*Validation scenario:\*\*



\- Two users have the username `arun`.

\- One user has the username `priya`.

\- Expected result: `Map.of("arun", 2L, "priya", 1L)`.



Copilot supplied a JUnit 5 test to demonstrate the duplicate-key failure in the original implementation and verify the corrected result.



\*\*Validation status:\*\* Corrected implementation reviewed. Copilot supplied a JUnit test, but the project-specific test has not yet been executed.



\*\*Evidence:\*\* `project-stream-correction-1-copilot.png`



\---



\### Correction 2 â€” Incorrect use of `distinct()`



\*\*Requirement:\*\* Return the username of every inactive user. Duplicate usernames must remain in the result, and the original encounter order must be preserved.



\*\*Flawed implementation reviewed with Copilot:\*\*



```java

public List<String> getInactiveUsernames() {

&#x20;   return users.stream()

&#x20;           .filter(user -> !user.isActive())

&#x20;           .map(AppUser::getUsername)

&#x20;           .distinct()

&#x20;           .toList();

}

```



\*\*Problem identified:\*\*



The `distinct()` operation removes duplicate values. Because it is placed after `map()`, it removes duplicate usernames rather than preserving one entry for every inactive user.



\*\*Corrected implementation:\*\*



```java

public List<String> getInactiveUsernames() {

&#x20;   return users.stream()

&#x20;           .filter(user -> !user.isActive())

&#x20;           .map(AppUser::getUsername)

&#x20;           .toList();

}

```



\*\*Validation scenario:\*\*



\- Two inactive users have the username `arun`.

\- One active user has the username `priya`.

\- Expected result: `List.of("arun", "arun")`.



Copilot supplied a JUnit 5 test to verify that duplicate usernames are preserved, active users are excluded, and encounter order remains unchanged.



\*\*Validation status:\*\* Corrected implementation reviewed. Copilot supplied a JUnit test, but the project-specific test has not yet been executed.



\*\*Evidence:\*\* `project-stream-correction-2-copilot.png`



\---



\## 2. SQL Corrections



\### Correction 1 â€” Incorrect placement of a LEFT JOIN filter



\*\*Requirement:\*\* Return every project and count only tasks with status `IN\_PROGRESS`, including projects with zero matching tasks.



\*\*Flawed query reviewed with Copilot:\*\*



```sql

SELECT

&#x20;   p.project\_id,

&#x20;   p.project\_name,

&#x20;   COUNT(t.task\_id) AS in\_progress\_tasks

FROM project AS p

LEFT JOIN task AS t

&#x20;   ON t.project\_id = p.project\_id

WHERE t.status = 'IN\_PROGRESS'

GROUP BY p.project\_id, p.project\_name

ORDER BY p.project\_id;

```



\*\*Problem identified:\*\*



The condition in the `WHERE` clause filters out rows where the task columns are NULL. Consequently, projects without matching `IN\_PROGRESS` tasks disappear, defeating the purpose of the `LEFT JOIN`.



\*\*Corrected query:\*\*



```sql

SELECT

&#x20;   p.project\_id,

&#x20;   p.project\_name,

&#x20;   COUNT(t.task\_id) AS in\_progress\_tasks

FROM project AS p

LEFT JOIN task AS t

&#x20;   ON t.project\_id = p.project\_id

&#x20;  AND t.status = 'IN\_PROGRESS'

GROUP BY p.project\_id, p.project\_name

ORDER BY p.project\_id;

```



\*\*Correction explained:\*\*



Moving the status condition into the `ON` clause preserves all projects. Only matching `IN\_PROGRESS` tasks are included in the join. `COUNT(t.task\_id)` returns zero when no task matches.



\*\*Validation against the Kanban database:\*\*



| Project | Expected count | Actual count |

|---|---:|---:|

| Kanban Application | 1 | 1 |

| E-Commerce Portal | 1 | 1 |

| Learning Management System | 0 | 0 |



\*\*Validation status:\*\* Corrected query executed successfully in pgAdmin. All three actual results matched the expected results.



\*\*Evidence:\*\* `project-sql-correction-2-results.png`



\---



\### Correction 2 â€” Incorrect use of COUNT(\*) with LEFT JOIN



\*\*Requirement:\*\* Return one row for every project membership, including users without assigned tasks. Count only tasks assigned to that user in the corresponding project.



\*\*Flawed expression reviewed with Copilot:\*\*



```sql

COUNT(\*) AS total\_tasks\_assigned

```



\*\*Problem identified:\*\*



A `LEFT JOIN` produces a NULL-extended row when no task matches a project membership. `COUNT(\*)` counts that row and incorrectly returns 1 for a membership without assigned tasks.



\*\*Corrected expression:\*\*



```sql

COUNT(t.task\_id) AS total\_tasks\_assigned

```



\*\*Corrected query:\*\*



```sql

SELECT

&#x20;   pm.project\_id,

&#x20;   u.username,

&#x20;   COUNT(t.task\_id) AS total\_tasks\_assigned,

&#x20;   COALESCE(SUM(t.estimated\_hours), 0.00) AS total\_estimated\_hours

FROM project\_member AS pm

JOIN app\_user AS u

&#x20;   ON u.user\_id = pm.user\_id

LEFT JOIN task AS t

&#x20;   ON t.project\_id = pm.project\_id

&#x20;  AND t.assigned\_to = pm.user\_id

GROUP BY pm.project\_id, pm.user\_id, u.username

ORDER BY pm.project\_id, u.username;

```



\*\*Correction explained:\*\*



`COUNT(t.task\_id)` ignores NULL task IDs and counts only actual matching tasks. The two join conditions ensure that a task is counted only for the correct project and assigned user. `COALESCE` displays zero estimated hours when no task matches.



\*\*Validation against the Kanban database:\*\*



\- Membership rows returned: 10

\- Assigned tasks counted: 11

\- Total estimated hours: 94.00

\- Memberships with zero assigned tasks: 4

\- Memberships without matching tasks correctly returned zero tasks and zero estimated hours.



\*\*Validation status:\*\* Corrected query executed successfully in pgAdmin. All 10 rows and aggregate totals matched the actual database results.



\*\*Evidence:\*\*

\- `project-sql-count-correction-copilot.png`

\- `project-sql-count-correction-results.png`



\---



\## 3. Additional AI Validation Finding



\### Incorrect expected results for the member workload report



Copilot generated a member workload SQL query with a correct join structure, but its predicted per-member results did not match the actual seed data.



For Project 1, the discrepancy was:



| User | Copilot prediction | Actual database result |

|---|---|---|

| rahul\_dev | 3 tasks / 20.00 hours | 2 tasks / 17.00 hours |

| sneha\_test | 1 task / 10.00 hours | 2 tasks / 13.00 hours |



The SQL query itself was correct. The error was in Copilot's predicted expected results.



The actual totals were:



\- 10 project memberships

\- 11 assigned tasks

\- 94.00 estimated hours



\*\*Lesson:\*\* AI-generated expected results must be checked against the actual seed data and executed query output.



\*\*Evidence:\*\* `project-sql-review-1-results.png`



\---



\## 4. Other AI Validation Exercises



The following exercises were also generated or reviewed with Copilot and successfully validated:



\- Three Java Stream exercises: product quantities, customer revenue, and high-value delivered orders. Maven test results: 3 tests passed, 0 failures, 0 errors.

\- Three SQL reports using the Day 20 e-commerce practice database. All three outputs matched the expected results.

\- A project-level SQL report using separate aggregate summaries for tasks, comments, and time logs. Actual results matched Copilot's expected results.



These are recorded as successful validations, not corrections.



\---



\## 5. Lessons Learned



1\. Use a merge-aware collector or `groupingBy()` when duplicate keys are possible.

2\. Avoid `distinct()` when the requirement is to preserve duplicate values.

3\. Place optional-side filters in a `LEFT JOIN` condition when unmatched parent records must remain.

4\. Use `COUNT(non\_nullable\_child\_primary\_key)` rather than `COUNT(\*)` to count matching child records after a `LEFT JOIN`.

5\. Aggregate independent one-to-many relationships separately to prevent join fan-out.

6\. Validate AI-generated SQL with actual database rows and known expected totals.

7\. Review generated Java code and tests instead of assuming AI output is correct.



\---



\## 6. Evidence Location



All Day 23 evidence screenshots are stored in:



`Daily\_Tasks/day-23-ai-integration-modern-java/evidence/`



The screenshots document Copilot reviews, proposed Java corrections, SQL corrections, and actual pgAdmin query results.



\*\*Final outcome:\*\* Two Java Stream corrections and two SQL corrections were identified and reviewed. Both corrected SQL queries were executed and validated against the Kanban database. The Java corrections were reviewed with Copilot and have proposed JUnit tests awaiting execution in the project.


## Day 32 â€” Spring Data JPA: Task Service

**Project:** Kanban Task Service
**AI assistance:** Used to inspect the existing Task Service contracts and tests, review the approved isolated database design, implement JPA entity and repository persistence, prepare the Flyway migration, and update documentation and tests.

The implementation replaces in-memory task storage with Spring Data JPA and configures a separate PostgreSQL database named `kanban_task_db`. The task migration contains only task-owned fields; project and assignee identifiers remain values without cross-service foreign keys. No Auth Service files or `kanban_db` objects were changed.

The existing API DTOs, task status and priority values, page-size limit, ascending task ID ordering, and HTTP 409 stale-version behavior were retained. JPA `@Version` now performs database optimistic locking.

Tests were run against an isolated in-memory H2 database with Flyway disabled. The final Task Service suite passed: 19 tests, 0 failures, 0 errors, and 0 skipped. Separate PostgreSQL verification used `kanban_task_db`; Flyway applied the migration, API operations and version conflicts were verified, and task persistence after application restart was confirmed. Auth Service and `kanban_db` were not modified. Generated code and test behavior were reviewed and adjusted against the existing project tests.

The Day 32 evidence is stored centrally at `Daily_Tasks/day-32-spring-data-jpa/evidence/`. Task Service screenshots are `06-task-service-postgresql-started.png`, `07-kanban-swagger-create-task.png`, `08-kanban-get-tasks.png`, `09-kanban-put-version-increment.png`, `10-kanban-stale-version-conflict.png`, `11-kanban-patch-version-increment.png`, and `12-kanban-postgres-record.png`. No separate screenshot showing the application restart was captured; restart persistence was verified separately.

## Day 38 — JWT Authentication and IDOR Prevention

Copilot assisted with implementation review and generated JWT refresh, revocation, ownership, migration, test and documentation structures.

Human and automated verification confirmed:

- Auth Service access tokens are fixed at exactly 300 seconds.
- Refresh tokens are opaque, hashed at rest, rotated, and revoked on logout.
- JWT parsing rejects missing subject, JTI, expiration, or access-token type.
- Public registration does not allow ADMIN role selection.
- Task Service derives ownership from the authenticated JWT subject.
- Normal users cannot access or modify another user's private task.
- ADMIN access follows the documented administrative policy.
- H2 tests provide isolated Auth and Task verification.

Live PostgreSQL verification was not claimed because database credentials were not available for a live Auth database session.

## Focused Logout Revocation Review

The logout review identified that Auth `revoked_access_token` storage was not previously consulted by Task Service. Copilot implemented an internal, key-protected revocation lookup and Task fail-closed handling.

Verified behavior now includes:

- Auth logout stores the access-token JTI.
- Task Service consults the Auth internal revocation endpoint before setting authentication.
- Revocation lookup failures reject access as a secure fail-closed behavior.
- Tests cover successful access before logout, rejected access after revocation, and rejected refresh reuse.

\## Day 37 - Authentication and Authorization

**Project:** Kanban Auth Service and Task Service

**AI assistance:** GitHub Copilot reviewed the existing JPA entities, repositories, role classes, controllers, test configuration, and Spring Boot versions. It implemented a database-backed user principal, BCrypt password encoding, JWT issuance and validation, Spring Security filter chains, JSON 401/403 responses, and method-level authorization while preserving existing task APIs and DTOs.

**Review findings:** The existing independent services had no shared authentication. Copilot used a signed JWT with a shared environment-configured secret instead of trusting session state or database identity across service boundaries. It also identified and fixed 403 handling for `@PreAuthorize` exceptions and worker-thread security propagation in concurrent Task tests.

**Validation:** Auth Service tests passed 22 tests with 0 failures, 0 errors, and 0 skipped. Task Service tests passed 25 tests with 0 failures, 0 errors, and 0 skipped. Both suites used H2 or MockMvc security contexts and did not require live PostgreSQL.

\## Day 37 - Live Verification Follow-up

GitHub Copilot also reviewed live startup configuration and Maven verification. PostgreSQL ports 5432 and 5433 were reachable, but no `KANBAN_*` runtime database variables were present. Live startup was attempted without inventing credentials:

- Auth Service failed at Flyway startup because SCRAM password authentication had no password.
- Task Service failed because `KANBAN_TASK_DB_USERNAME` was not configured, and its resolved username was therefore rejected.
- No live health, registration, login, or cross-service JWT success is claimed.
- Both attempted Maven processes were stopped; no service remains listening on ports 8081 or 8083.

The complete Maven suites were rerun. Auth Service passed 22 tests and Task Service passed 26 tests, with 0 failures and 0 errors. Test secrets and H2 databases remained isolated from production configuration.
