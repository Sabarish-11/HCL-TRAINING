-- =====================================================
-- DAY 21: PROJECT CONSTRAINTS, INDEXES AND VIEW
-- Database: day20_kanban_reports
-- Purpose: Additive migration to the Day 20 reporting schema
-- =====================================================

-- SECTION 1: SUPPORTING UNIQUE KEYS

-- These keys support the composite foreign keys below.
ALTER TABLE sprint
ADD CONSTRAINT uq_sprint_project_sprint
UNIQUE (project_id, sprint_id);

ALTER TABLE task
ADD CONSTRAINT uq_task_project_task
UNIQUE (project_id, task_id);

-- A project cannot have two sprints with the same name.
ALTER TABLE sprint
ADD CONSTRAINT uq_sprint_project_name
UNIQUE (project_id, sprint_name);


-- SECTION 2: BUSINESS-RULE FOREIGN KEYS

-- A task can only reference a sprint belonging to its project.
-- A NULL sprint_id remains valid for tasks not yet assigned to a sprint.
ALTER TABLE task
ADD CONSTRAINT fk_task_project_sprint
FOREIGN KEY (project_id, sprint_id)
REFERENCES sprint (project_id, sprint_id);

-- An assigned user must be a member of the task's project.
-- A NULL assigned_to remains valid for unassigned tasks.
ALTER TABLE task
ADD CONSTRAINT fk_task_project_assignee
FOREIGN KEY (project_id, assigned_to)
REFERENCES project_member (project_id, user_id);

-- The task creator must be a member of the task's project.
ALTER TABLE task
ADD CONSTRAINT fk_task_project_creator
FOREIGN KEY (project_id, created_by)
REFERENCES project_member (project_id, user_id);


-- SECTION 3: JUSTIFIED COMPOSITE INDEXES

-- Supports project board filtering by status and priority.
CREATE INDEX idx_task_project_status_priority
ON task (project_id, status, priority);

-- Supports member time-tracking history and date-based reports.
CREATE INDEX idx_time_log_user_logged_at
ON time_log (user_id, logged_at DESC);


-- SECTION 4: PROJECT REPORTING VIEW

-- Aggregates task and time-log metrics without multiplying
-- task estimates when a task has multiple time-log entries.
CREATE OR REPLACE VIEW project_workload_summary AS
WITH task_time AS (
    SELECT
        task_id,
        SUM(hours_logged) AS logged_hours
    FROM time_log
    GROUP BY task_id
)
SELECT
    p.project_id,
    p.project_name,
    p.status AS project_status,
    COUNT(t.task_id) AS total_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status = 'BACKLOG') AS backlog_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status = 'TODO') AS todo_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status = 'IN_PROGRESS') AS in_progress_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status = 'REVIEW') AS review_tasks,
    COUNT(t.task_id) FILTER (WHERE t.status = 'DONE') AS completed_tasks,
    COALESCE(SUM(t.estimated_hours), 0)::NUMERIC(12,2) AS estimated_hours,
    COALESCE(SUM(tt.logged_hours), 0)::NUMERIC(12,2) AS logged_hours
FROM project p
LEFT JOIN task t
    ON t.project_id = p.project_id
LEFT JOIN task_time tt
    ON tt.task_id = t.task_id
GROUP BY
    p.project_id,
    p.project_name,
    p.status;


-- SECTION 5: BUSINESS-RULE REJECTION TESTS

DO $$
DECLARE
    project_one BIGINT;
    project_two BIGINT;
    sprint_from_other_project BIGINT;
    member_from_other_project BIGINT;
    valid_member BIGINT;
BEGIN
    SELECT project_id INTO project_one
    FROM project
    ORDER BY project_id
    LIMIT 1;

    SELECT project_id INTO project_two
    FROM project
    WHERE project_id <> project_one
    ORDER BY project_id
    LIMIT 1;

    SELECT sprint_id INTO sprint_from_other_project
    FROM sprint
    WHERE project_id = project_two
    ORDER BY sprint_id
    LIMIT 1;

    SELECT user_id INTO valid_member
    FROM project_member
    WHERE project_id = project_one
    ORDER BY user_id
    LIMIT 1;

    SELECT u.user_id INTO member_from_other_project
    FROM app_user u
    WHERE NOT EXISTS (
        SELECT 1
        FROM project_member pm
        WHERE pm.project_id = project_one
          AND pm.user_id = u.user_id
    )
    ORDER BY u.user_id
    LIMIT 1;

    -- Test 1: Duplicate sprint name in the same project.
    BEGIN
        INSERT INTO sprint (
            project_id, sprint_name, start_date, end_date
        )
        SELECT project_id, sprint_name, start_date, end_date
        FROM sprint
        WHERE project_id = project_one
        LIMIT 1;

        RAISE EXCEPTION 'FAIL: Duplicate sprint name was accepted';
    EXCEPTION WHEN unique_violation THEN
        RAISE NOTICE 'PASS: Duplicate sprint name rejected';
    END;

    -- Test 2: Task assigned to a sprint from another project.
    BEGIN
        INSERT INTO task (
            project_id, sprint_id, title, created_by
        )
        VALUES (
            project_one, sprint_from_other_project,
            'Constraint test - wrong sprint', valid_member
        );

        RAISE EXCEPTION 'FAIL: Cross-project sprint assignment was accepted';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE 'PASS: Cross-project sprint assignment rejected';
    END;

    -- Test 3: Assignee is not a member of the task project.
    BEGIN
        INSERT INTO task (
            project_id, title, assigned_to, created_by
        )
        VALUES (
            project_one, 'Constraint test - invalid assignee',
            member_from_other_project, valid_member
        );

        RAISE EXCEPTION 'FAIL: Non-member assignee was accepted';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE 'PASS: Non-member assignee rejected';
    END;

    -- Test 4: Creator is not a member of the task project.
    BEGIN
        INSERT INTO task (
            project_id, title, created_by
        )
        VALUES (
            project_one, 'Constraint test - invalid creator',
            member_from_other_project
        );

        RAISE EXCEPTION 'FAIL: Non-member creator was accepted';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE 'PASS: Non-member creator rejected';
    END;
END $$;

-- End of Day 21 project migration.