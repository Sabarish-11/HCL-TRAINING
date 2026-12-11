-- Assignment 5: Sample Data
-- MySQL 8.0.41

USE assignment05_student_course_db;

-- 1. Insert 10 students
INSERT INTO student
(student_id, student_name, department, email, admission_date)
VALUES
(1, 'Asha Nair', 'CSE', 'asha.a5@example.com', '2025-06-10'),
(2, 'Rahul Menon', 'IT', 'rahul.a5@example.com', '2025-06-12'),
(3, 'Priya Sharma', 'ECE', 'priya.a5@example.com', '2025-06-15'),
(4, 'Kiran Patel', 'CSE', 'kiran.a5@example.com', '2025-06-18'),
(5, 'Meera Iyer', 'IT', 'meera.a5@example.com', '2025-06-20'),
(6, 'Arjun Rao', 'MECH', 'arjun.a5@example.com', '2025-06-22'),
(7, 'Nisha Thomas', 'CSE', 'nisha.a5@example.com', '2025-06-25'),
(8, 'Dev Kumar', 'ECE', 'dev.a5@example.com', '2025-06-28'),
(9, 'Sara Khan', 'MBA', 'sara.a5@example.com', '2025-07-01'),
(10, 'Ishan Verma', 'CIVIL', 'ishan.a5@example.com', '2025-07-05');


-- 2. Insert 5 courses
INSERT INTO course
(course_id, course_name, category, course_fee)
VALUES
(1, 'Java Programming', 'Programming', 12000.00),
(2, 'SQL Database Management', 'Database', 5000.00),
(3, 'Python Programming', 'Programming', 8000.00),
(4, 'Web Development', 'Development', 10000.00),
(5, 'Cloud Computing', 'Cloud', 15000.00);


-- 3. Insert 15 enrollment records
INSERT INTO enrollment
(enrollment_id, student_id, course_id,
 enrollment_date, score, status)
VALUES
(1, 1, 1, '2026-01-10', 92.00, 'COMPLETED'),
(2, 2, 1, '2026-01-11', 85.00, 'COMPLETED'),
(3, 3, 1, '2026-01-12', 78.00, 'ENROLLED'),
(4, 4, 1, '2026-01-13', 88.00, 'COMPLETED'),
(5, 5, 1, '2026-01-14', 91.00, 'COMPLETED'),

(6, 1, 2, '2026-02-01', 89.00, 'COMPLETED'),
(7, 2, 2, '2026-02-02', 76.00, 'ENROLLED'),
(8, 6, 2, '2026-02-03', 82.00, 'COMPLETED'),
(9, 7, 2, '2026-02-04', 94.00, 'COMPLETED'),

(10, 3, 3, '2026-03-01', 87.00, 'COMPLETED'),
(11, 4, 3, '2026-03-02', 73.00, 'ENROLLED'),
(12, 8, 3, '2026-03-03', 90.00, 'COMPLETED'),

(13, 5, 4, '2026-04-01', 84.00, 'COMPLETED'),
(14, 6, 4, '2026-04-02', 79.00, 'ENROLLED'),

(15, 9, 5, '2026-05-01', 95.00, 'COMPLETED');


-- 4. Verify inserted records
SELECT COUNT(*) AS total_students FROM student;

SELECT COUNT(*) AS total_courses FROM course;

SELECT COUNT(*) AS total_enrollments FROM enrollment;
