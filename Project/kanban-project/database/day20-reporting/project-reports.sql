
-- ============================================================
-- JFS-28 KANBAN PROJECT
-- Day 20: Five Business Reports
-- Database: day20_kanban_reports
--
-- Run schema.sql and seed.sql before executing this file.
-- All reports use PostgreSQL syntax.
-- ============================================================


-- ============================================================
-- REPORT 1: PROJECT TASK SUMMARY
-- Business purpose:
-- Show total, completed, and pending tasks for every project.
-- LEFT JOIN keeps projects with zero tasks in the report.
-- ============================================================

SELECT
    p.project_id,
    p.project_name,
    COUNT(t.task_id) AS total_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status = 'DONE')
        AS completed_tasks,
    COUNT(t.task_id) FILTER (
        WHERE t.status <> 'DONE'
    ) AS pending_tasks,
    ROUND(
        100.0 * COUNT(t.task_id) FILTER (WHERE t.status = 'DONE')
        / NULLIF(COUNT(t.task_id), 0),
        2
    ) AS completion_percentage
FROM project p
LEFT JOIN task t
    ON p.project_id = t.project_id
GROUP BY
    p.project_id,
    p.project_name
ORDER BY
    p.project_id;


-- ============================================================
-- REPORT 2: MEMBER WORKLOAD
-- Business purpose:
-- Identify members with at least two assigned tasks
-- in each project.
-- HAVING filters grouped results.
-- ============================================================

SELECT
    p.project_name,
    u.username,
    pm.member_role,
    COUNT(t.task_id) AS assigned_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status = 'DONE')
        AS completed_tasks
FROM project_member pm
INNER JOIN project p
    ON pm.project_id = p.project_id
INNER JOIN app_user u
    ON pm.user_id = u.user_id
LEFT JOIN task t
    ON t.project_id = pm.project_id
    AND t.assigned_to = pm.user_id
GROUP BY
    p.project_id,
    p.project_name,
    u.user_id,
    u.username,
    pm.member_role
HAVING COUNT(t.task_id) >= 2
ORDER BY
    p.project_name,
    assigned_tasks DESC;


-- ============================================================
-- REPORT 3: SPRINT PROGRESS
-- Business purpose:
-- Compare completed tasks with total tasks in every sprint.
-- LEFT JOIN keeps sprints without tasks.
-- ============================================================

SELECT
    s.sprint_id,
    p.project_name,
    s.sprint_name,
    s.status AS sprint_status,
    COUNT(t.task_id) AS total_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status = 'DONE')
        AS completed_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status <> 'DONE')
        AS remaining_tasks,
    ROUND(
        100.0 * COUNT(t.task_id) FILTER (WHERE t.status = 'DONE')
        / NULLIF(COUNT(t.task_id), 0),
        2
    ) AS completion_percentage
FROM sprint s
INNER JOIN project p
    ON s.project_id = p.project_id
LEFT JOIN task t
    ON s.sprint_id = t.sprint_id
GROUP BY
    s.sprint_id,
    p.project_name,
    s.sprint_name,
    s.status
ORDER BY
    p.project_name,
    s.sprint_id;


-- ============================================================
-- REPORT 4: MEMBER TIME TRACKING
-- Business purpose:
-- Calculate total hours logged by each project member.
-- Includes members who have not logged any time.
-- Separate task/time-log relationship avoids multiplying
-- hours through unrelated one-to-many joins.
-- ============================================================

SELECT
    p.project_name,
    u.username,
    COUNT(DISTINCT tl.task_id) AS tasks_with_time_logged,
    COALESCE(SUM(tl.hours_logged), 0) AS total_hours_logged
FROM project_member pm
INNER JOIN project p
    ON pm.project_id = p.project_id
INNER JOIN app_user u
    ON pm.user_id = u.user_id
LEFT JOIN task t
    ON t.project_id = pm.project_id
LEFT JOIN time_log tl
    ON tl.task_id = t.task_id
    AND tl.user_id = pm.user_id
GROUP BY
    p.project_id,
    p.project_name,
    u.user_id,
    u.username
ORDER BY
    p.project_name,
    total_hours_logged DESC;


-- ============================================================
-- REPORT 5: PROJECT ACTIVITY AND COMMENT SUMMARY
-- Business purpose:
-- Compare activity events and comments for each project.
-- CTEs aggregate activity and comments separately before
-- joining them to projects, avoiding inflated counts.
-- HAVING filters projects with at least one interaction.
-- ============================================================

WITH activity_summary AS (
    SELECT
        project_id,
        COUNT(*) AS activity_count
    FROM activity
    GROUP BY project_id
),
comment_summary AS (
    SELECT
        t.project_id,
        COUNT(c.comment_id) AS comment_count
    FROM task t
    INNER JOIN comment c
        ON t.task_id = c.task_id
    GROUP BY t.project_id
)
SELECT
    p.project_id,
    p.project_name,
    COALESCE(MAX(a.activity_count), 0) AS total_activities,
    COALESCE(MAX(cs.comment_count), 0) AS total_comments,
    COALESCE(MAX(a.activity_count), 0)
        + COALESCE(MAX(cs.comment_count), 0)
        AS total_interactions
FROM project p
LEFT JOIN activity_summary a
    ON p.project_id = a.project_id
LEFT JOIN comment_summary cs
    ON p.project_id = cs.project_id
GROUP BY
    p.project_id,
    p.project_name
HAVING
    COALESCE(MAX(a.activity_count), 0)
    + COALESCE(MAX(cs.comment_count), 0) > 0
ORDER BY
    total_interactions DESC;


-- ============================================================
-- END OF FIVE BUSINESS REPORTS
-- ============================================================
