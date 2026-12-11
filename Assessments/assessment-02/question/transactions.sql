-- Assessment 2: Transaction and CRUD Demonstration
-- Database: MySQL 8.0
-- Storage engine: InnoDB

USE assessment2_course_enrollment;

-- 1. INSERT and COMMIT demonstration
START TRANSACTION;

INSERT INTO student
(student_id, student_name, department, email, admission_date)
VALUES
(11, 'Commit Demo', 'CSE', 'commit.demo@example.com', '2026-12-10');

COMMIT;

-- Verify that the committed record exists
SELECT *
FROM student
WHERE student_id = 11;


-- 2. UPDATE and COMMIT demonstration
START TRANSACTION;

UPDATE student
SET department = 'IT'
WHERE student_id = 11;

COMMIT;

SELECT student_id, student_name, department
FROM student
WHERE student_id = 11;


-- 3. DELETE and ROLLBACK demonstration
START TRANSACTION;

DELETE FROM student
WHERE student_id = 11;

-- The record is temporarily deleted inside this transaction
SELECT COUNT(*) AS records_before_rollback
FROM student
WHERE student_id = 11;

ROLLBACK;

-- The record is restored by ROLLBACK
SELECT *
FROM student
WHERE student_id = 11;


-- 4. Cleanup: permanently remove the demonstration record
START TRANSACTION;

DELETE FROM student
WHERE student_id = 11;

COMMIT;

-- Confirm the original 10 student records remain
SELECT COUNT(*) AS final_student_count
FROM student;
