
-- ============================================================
-- Day 22 Main Project Task: Transaction Management
-- Project: JFS-28 Kanban Application
-- Database: day20_kanban_reports
-- Database Engine: PostgreSQL
--
-- Critical operation: Task reassignment
-- Concurrency control: SELECT ... FOR UPDATE
-- Atomicity: Task update and activity log in one transaction
-- ============================================================


-- ============================================================
-- 1. Verify the task and target project member
-- ============================================================

SELECT
    t.task_id,
    t.title,
    t.assigned_to,
    existing_user.username AS current_assignee,
    target.user_id AS new_assignee_id,
    target.username AS new_assignee
FROM task t
JOIN app_user existing_user
    ON existing_user.user_id = t.assigned_to
JOIN project_member pm
    ON pm.project_id = t.project_id
   AND pm.user_id = 4
JOIN app_user target
    ON target.user_id = pm.user_id
WHERE t.task_id = 5
  AND t.project_id = 1
  AND target.active = TRUE;


-- ============================================================
-- 2. Successful Task Reassignment Transaction
-- Reassign Task 5 from rahul_dev (3) to sneha_test (4).
-- ============================================================

BEGIN;

-- Lock the task row to prevent concurrent reassignment.
SELECT
    task_id,
    project_id,
    assigned_to
FROM task
WHERE task_id = 5
  AND project_id = 1
FOR UPDATE;


-- Update only if the target user is active
-- and belongs to the same project.
DO $$
DECLARE
    affected_rows INTEGER;
BEGIN
    UPDATE task t
    SET assigned_to = 4
    WHERE t.task_id = 5
      AND t.project_id = 1
      AND EXISTS (
          SELECT 1
          FROM project_member pm
          JOIN app_user u
              ON u.user_id = pm.user_id
          WHERE pm.project_id = t.project_id
            AND pm.user_id = 4
            AND u.active = TRUE
      );

    GET DIAGNOSTICS affected_rows = ROW_COUNT;

    IF affected_rows <> 1 THEN
        RAISE EXCEPTION
            'Task reassignment failed: task or active project member not found';
    END IF;
END $$;


-- Record the reassignment in the activity log.
INSERT INTO activity (
    project_id,
    task_id,
    user_id,
    activity_type,
    activity_details
)
VALUES (
    1,
    5,
    2,
    'TASK_REASSIGNED',
    'Task reassigned from rahul_dev to sneha_test'
);

-- Commit both changes together.
COMMIT;


-- ============================================================
-- 3. Verify the committed transaction
-- ============================================================

SELECT
    t.task_id,
    t.title,
    u.username AS assigned_to,
    a.activity_type,
    a.activity_details
FROM task t
JOIN app_user u
    ON u.user_id = t.assigned_to
JOIN activity a
    ON a.task_id = t.task_id
WHERE t.task_id = 5
  AND a.activity_type = 'TASK_REASSIGNED'
ORDER BY a.activity_id DESC
LIMIT 1;


-- ============================================================
-- 4. Rollback Demonstration
-- Temporarily update the task, then force an FK violation.
--
-- IMPORTANT:
-- Execute from BEGIN through the failing INSERT together.
-- After the expected error, execute ROLLBACK separately.
-- Do not execute the entire file as one script.
-- ============================================================

BEGIN;

-- Lock the task row.
SELECT
    task_id,
    assigned_to
FROM task
WHERE task_id = 5
  AND project_id = 1
FOR UPDATE;

-- Temporarily reassign the task to rahul_dev.
UPDATE task
SET assigned_to = 3
WHERE task_id = 5
  AND project_id = 1;

-- Force a foreign-key violation inside the same transaction.
INSERT INTO activity (
    project_id,
    task_id,
    user_id,
    activity_type,
    activity_details
)
VALUES (
    1,
    5,
    999999,
    'TASK_REASSIGNED',
    'This activity should fail and be rolled back.'
);

-- After the expected error, execute this separately:
-- ROLLBACK;


-- ============================================================
-- 5. Verify rollback
-- Expected:
-- assigned_to = sneha_test
-- failed_activity_count = 0
-- ============================================================

SELECT
    t.task_id,
    t.title,
    u.username AS assigned_to,
    COUNT(a.activity_id) FILTER (
        WHERE a.activity_details =
        'This activity should fail and be rolled back.'
    ) AS failed_activity_count
FROM task t
JOIN app_user u
    ON u.user_id = t.assigned_to
LEFT JOIN activity a
    ON a.task_id = t.task_id
WHERE t.task_id = 5
  AND t.project_id = 1
GROUP BY
    t.task_id,
    t.title,
    u.username;


-- ============================================================
-- 6. Two-Session Concurrency Demonstration
-- Run the following statements manually in TWO Query Tools.
--
-- SESSION A:
-- BEGIN;
-- SELECT task_id, assigned_to
-- FROM task
-- WHERE task_id = 5 AND project_id = 1
-- FOR UPDATE;
--
-- SESSION B:
-- BEGIN;
-- SELECT task_id, assigned_to
-- FROM task
-- WHERE task_id = 5 AND project_id = 1
-- FOR UPDATE;
--
-- Session B waits while Session A holds the row lock.
--
-- SESSION A:
-- UPDATE task
-- SET assigned_to = 3
-- WHERE task_id = 5 AND project_id = 1;
-- COMMIT;
--
-- SESSION B:
-- The waiting SELECT completes and reads assigned_to = 3.
-- ROLLBACK;
--
-- This demonstrates row-level locking and visibility
-- of the latest committed row under READ COMMITTED.
-- ============================================================


-- ============================================================
-- 7. Restore the original task assignment
-- Restore Task 5 to sneha_test (user ID 4).
-- Record the restoration in the activity log.
-- ============================================================

BEGIN;

UPDATE task
SET assigned_to = 4
WHERE task_id = 5
  AND project_id = 1
  AND EXISTS (
      SELECT 1
      FROM project_member pm
      JOIN app_user u
          ON u.user_id = pm.user_id
      WHERE pm.project_id = 1
        AND pm.user_id = 4
        AND u.active = TRUE
  );

INSERT INTO activity (
    project_id,
    task_id,
    user_id,
    activity_type,
    activity_details
)
VALUES (
    1,
    5,
    2,
    'TASK_REASSIGNED',
    'Task assignment restored to sneha_test after concurrency demonstration'
);

COMMIT;


-- ============================================================
-- 8. Final Verification
-- Expected:
-- assigned_to = sneha_test
-- reassignment_events >= 2
-- ============================================================

SELECT
    t.task_id,
    t.title,
    u.username AS assigned_to,
    COUNT(a.activity_id) FILTER (
        WHERE a.activity_type = 'TASK_REASSIGNED'
    ) AS reassignment_events
FROM task t
JOIN app_user u
    ON u.user_id = t.assigned_to
LEFT JOIN activity a
    ON a.task_id = t.task_id
WHERE t.task_id = 5
  AND t.project_id = 1
GROUP BY
    t.task_id,
    t.title,
    u.username;
