
-- ============================================================
-- JFS-28 KANBAN PROJECT
-- Day 20: Reporting Sample Data
-- Database: day20_kanban_reports
-- All records are fictional.
-- Run schema.sql before this file.
-- ============================================================

-- 1. APP USERS
INSERT INTO app_user (username, email, role, active) VALUES
('admin_john', 'john.admin@example.com', 'ADMIN', TRUE),
('priya_manager', 'priya.manager@example.com', 'PROJECT_MANAGER', TRUE),
('rahul_dev', 'rahul.dev@example.com', 'MEMBER', TRUE),
('sneha_test', 'sneha.test@example.com', 'MEMBER', TRUE),
('arun_dev', 'arun.dev@example.com', 'MEMBER', TRUE),
('meera_dev', 'meera.dev@example.com', 'MEMBER', FALSE);

-- 2. PROJECTS
INSERT INTO project (project_name, description, status, created_by) VALUES
('Kanban Application', 'Core task management platform', 'ACTIVE', 1),
('E-Commerce Portal', 'Online shopping platform development', 'ACTIVE', 2),
('Learning Management System', 'Online learning platform', 'COMPLETED', 1);

-- 3. PROJECT MEMBERS
INSERT INTO project_member (project_id, user_id, member_role) VALUES
(1, 1, 'PROJECT_MANAGER'),
(1, 2, 'PROJECT_MANAGER'),
(1, 3, 'MEMBER'),
(1, 4, 'MEMBER'),
(1, 5, 'MEMBER'),
(2, 2, 'PROJECT_MANAGER'),
(2, 3, 'MEMBER'),
(2, 5, 'MEMBER'),
(3, 1, 'PROJECT_MANAGER'),
(3, 4, 'MEMBER');

-- 4. SPRINTS
INSERT INTO sprint
(project_id, sprint_name, start_date, end_date, status) VALUES
(1, 'Sprint 1', '2026-11-01', '2026-11-14', 'COMPLETED'),
(1, 'Sprint 2', '2026-11-15', '2026-11-28', 'ACTIVE'),
(2, 'Sprint 1', '2026-11-10', '2026-11-24', 'COMPLETED'),
(2, 'Sprint 2', '2026-11-25', '2026-12-09', 'ACTIVE'),
(3, 'Final Sprint', '2026-10-01', '2026-10-15', 'COMPLETED');

-- 5. TASKS
INSERT INTO task
(project_id, sprint_id, title, description, status, priority,
 assigned_to, created_by, estimated_hours, due_date) VALUES
(1, 1, 'Design login page', 'Create login UI', 'DONE', 'HIGH', 3, 2, 5, '2026-11-05'),
(1, 1, 'Implement authentication', 'Build authentication flow', 'DONE', 'URGENT', 3, 2, 12, '2026-11-12'),
(1, 2, 'Create task dashboard', 'Build Kanban dashboard', 'IN_PROGRESS', 'HIGH', 4, 2, 10, '2026-11-22'),
(1, 2, 'Add task comments', 'Implement comments feature', 'TODO', 'MEDIUM', 5, 2, 6, '2026-11-26'),
(1, 2, 'Fix navigation bug', 'Resolve navigation issue', 'BACKLOG', 'LOW', 3, 2, 3, '2026-11-27'),
(2, 3, 'Product catalogue', 'Create product listing', 'DONE', 'HIGH', 5, 2, 8, '2026-11-18'),
(2, 3, 'Shopping cart', 'Implement cart functionality', 'DONE', 'URGENT', 3, 2, 10, '2026-11-23'),
(2, 4, 'Payment integration', 'Integrate payment gateway', 'IN_PROGRESS', 'URGENT', 3, 2, 15, '2026-12-05'),
(2, 4, 'Order history', 'Display customer orders', 'TODO', 'MEDIUM', 5, 2, 7, '2026-12-08'),
(3, 5, 'Course management', 'Build course module', 'DONE', 'HIGH', 4, 1, 10, '2026-10-08'),
(3, 5, 'Student dashboard', 'Build student dashboard', 'DONE', 'MEDIUM', 4, 1, 8, '2026-10-14');

-- 6. SUBTASKS
INSERT INTO subtask (task_id, title, status, assigned_to) VALUES
(1, 'Create login form', 'DONE', 3),
(1, 'Add form validation', 'DONE', 3),
(2, 'Configure security', 'DONE', 3),
(2, 'Implement token handling', 'DONE', 3),
(3, 'Build dashboard layout', 'DONE', 4),
(3, 'Connect dashboard API', 'IN_PROGRESS', 4),
(4, 'Create comment API', 'TODO', 5),
(6, 'Build product cards', 'DONE', 5),
(8, 'Configure payment API', 'IN_PROGRESS', 3),
(10, 'Create course page', 'DONE', 4);

-- 7. LABELS
INSERT INTO label (project_id, label_name) VALUES
(1, 'Backend'),
(1, 'Frontend'),
(1, 'Bug'),
(1, 'Authentication'),
(2, 'Backend'),
(2, 'Payment'),
(2, 'UI'),
(3, 'Frontend');

-- 8. TASK-LABEL RELATIONSHIPS
INSERT INTO task_label (task_id, label_id) VALUES
(1, 2),
(2, 1),
(2, 4),
(3, 2),
(4, 1),
(4, 3),
(5, 3),
(6, 7),
(7, 5),
(8, 6),
(9, 7),
(10, 8);

-- 9. COMMENTS
INSERT INTO comment (task_id, user_id, comment_text) VALUES
(1, 3, 'Login page completed.'),
(1, 4, 'UI review completed.'),
(2, 3, 'Authentication flow tested.'),
(3, 4, 'Dashboard layout is ready.'),
(3, 2, 'Please complete API integration.'),
(4, 5, 'Comment API work started.'),
(6, 5, 'Product catalogue completed.'),
(7, 3, 'Cart functionality tested.'),
(8, 3, 'Payment integration in progress.'),
(10, 4, 'Course module completed.');

-- 10. TIME LOGS
INSERT INTO time_log (task_id, user_id, hours_logged, description) VALUES
(1, 3, 3.00, 'Login form development'),
(1, 3, 2.00, 'Validation and testing'),
(2, 3, 5.00, 'Authentication implementation'),
(2, 3, 4.00, 'Token integration'),
(3, 4, 4.00, 'Dashboard UI'),
(3, 4, 2.50, 'API integration'),
(4, 5, 2.00, 'Comment API'),
(6, 5, 5.00, 'Product catalogue'),
(7, 3, 6.00, 'Shopping cart'),
(8, 3, 4.00, 'Payment integration'),
(8, 3, 3.00, 'Payment testing'),
(10, 4, 7.00, 'Course management');

-- 11. ACTIVITY
INSERT INTO activity
(project_id, task_id, user_id, activity_type, activity_details) VALUES
(1, 1, 3, 'TASK_COMPLETED', 'Login page completed'),
(1, 2, 3, 'TASK_COMPLETED', 'Authentication completed'),
(1, 3, 4, 'STATUS_CHANGED', 'Task moved to IN_PROGRESS'),
(1, 4, 5, 'TASK_CREATED', 'Comments feature created'),
(1, 5, 3, 'TASK_CREATED', 'Navigation bug recorded'),
(2, 6, 5, 'TASK_COMPLETED', 'Product catalogue completed'),
(2, 7, 3, 'TASK_COMPLETED', 'Shopping cart completed'),
(2, 8, 3, 'STATUS_CHANGED', 'Payment integration started'),
(2, 9, 5, 'TASK_CREATED', 'Order history task created'),
(3, 10, 4, 'TASK_COMPLETED', 'Course management completed');

-- ============================================================
-- END OF SAMPLE DATA
-- ============================================================
