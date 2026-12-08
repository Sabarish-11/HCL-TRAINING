
-- ============================================================
-- JFS-28 PROJECT & TASK MANAGEMENT (KANBAN)
-- Day 20: Reporting Database Schema
-- Database: day20_kanban_reports
--
-- NOTE:
-- This is a separate reporting/practice schema.
-- Proposed columns and relationships are based on the
-- official project functional requirements.
-- Existing Auth Service schema remains unchanged.
-- ============================================================

-- 1. APP USERS
CREATE TABLE IF NOT EXISTS app_user (
    user_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(30) NOT NULL
        CHECK (role IN ('ADMIN', 'PROJECT_MANAGER', 'MEMBER')),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. PROJECTS
CREATE TABLE IF NOT EXISTS project (
    project_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    project_name VARCHAR(150) NOT NULL,
    description TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('PLANNED', 'ACTIVE', 'COMPLETED', 'ARCHIVED')),
    created_by BIGINT NOT NULL REFERENCES app_user(user_id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. PROJECT MEMBERS
CREATE TABLE IF NOT EXISTS project_member (
    project_id BIGINT NOT NULL REFERENCES project(project_id),
    user_id BIGINT NOT NULL REFERENCES app_user(user_id),
    member_role VARCHAR(30) NOT NULL
        CHECK (member_role IN ('PROJECT_MANAGER', 'MEMBER')),
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id, user_id)
);

-- 4. SPRINTS
CREATE TABLE IF NOT EXISTS sprint (
    sprint_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES project(project_id),
    sprint_name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANNED'
        CHECK (status IN ('PLANNED', 'ACTIVE', 'COMPLETED')),
    CHECK (end_date >= start_date)
);

-- 5. TASKS
CREATE TABLE IF NOT EXISTS task (
    task_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES project(project_id),
    sprint_id BIGINT REFERENCES sprint(sprint_id),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'BACKLOG'
        CHECK (status IN ('BACKLOG', 'TODO', 'IN_PROGRESS', 'REVIEW', 'DONE')),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM'
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    assigned_to BIGINT REFERENCES app_user(user_id),
    created_by BIGINT NOT NULL REFERENCES app_user(user_id),
    estimated_hours NUMERIC(8,2) CHECK (estimated_hours >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    due_date DATE
);

-- 6. SUBTASKS
CREATE TABLE IF NOT EXISTS subtask (
    subtask_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES task(task_id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'TODO'
        CHECK (status IN ('TODO', 'IN_PROGRESS', 'DONE')),
    assigned_to BIGINT REFERENCES app_user(user_id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 7. LABELS
CREATE TABLE IF NOT EXISTS label (
    label_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES project(project_id),
    label_name VARCHAR(80) NOT NULL,
    UNIQUE (project_id, label_name)
);

-- 8. TASK-LABEL BRIDGE (MANY-TO-MANY)
CREATE TABLE IF NOT EXISTS task_label (
    task_id BIGINT NOT NULL REFERENCES task(task_id) ON DELETE CASCADE,
    label_id BIGINT NOT NULL REFERENCES label(label_id) ON DELETE CASCADE,
    PRIMARY KEY (task_id, label_id)
);

-- 9. COMMENTS
CREATE TABLE IF NOT EXISTS comment (
    comment_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES task(task_id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES app_user(user_id),
    comment_text TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 10. TIME LOGS
CREATE TABLE IF NOT EXISTS time_log (
    time_log_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES task(task_id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES app_user(user_id),
    hours_logged NUMERIC(8,2) NOT NULL CHECK (hours_logged > 0),
    logged_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description TEXT
);

-- 11. ACTIVITY
CREATE TABLE IF NOT EXISTS activity (
    activity_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES project(project_id),
    task_id BIGINT REFERENCES task(task_id) ON DELETE SET NULL,
    user_id BIGINT NOT NULL REFERENCES app_user(user_id),
    activity_type VARCHAR(100) NOT NULL,
    activity_details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- INDEXES FOR COMMON REPORTING JOINS
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_project_created_by
    ON project(created_by);

CREATE INDEX IF NOT EXISTS idx_project_member_user
    ON project_member(user_id);

CREATE INDEX IF NOT EXISTS idx_task_project
    ON task(project_id);

CREATE INDEX IF NOT EXISTS idx_task_sprint
    ON task(sprint_id);

CREATE INDEX IF NOT EXISTS idx_task_assigned_to
    ON task(assigned_to);

CREATE INDEX IF NOT EXISTS idx_subtask_task
    ON subtask(task_id);

CREATE INDEX IF NOT EXISTS idx_sprint_project
    ON sprint(project_id);

CREATE INDEX IF NOT EXISTS idx_comment_task
    ON comment(task_id);

CREATE INDEX IF NOT EXISTS idx_time_log_task
    ON time_log(task_id);

CREATE INDEX IF NOT EXISTS idx_activity_project
    ON activity(project_id);

CREATE INDEX IF NOT EXISTS idx_activity_task
    ON activity(task_id);

-- ============================================================
-- END OF REPORTING SCHEMA
-- ============================================================
