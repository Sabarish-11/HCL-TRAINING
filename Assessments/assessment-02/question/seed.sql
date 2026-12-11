-- Assessment 2: Online Course Enrollment Management
-- Sample data for MySQL 8.0

USE assessment2_course_enrollment;

-- 1. Insert 10 students
INSERT INTO student
(student_id, student_name, department, email, admission_date)
VALUES
(1, 'Asha Nair', 'CSE', 'asha@example.com', '2025-06-10'),
(2, 'Rahul Menon', 'CSE', 'rahul@example.com', '2025-06-12'),
(3, 'Priya Sharma', 'ECE', 'priya@example.com', '2025-06-15'),
(4, 'Kiran Patel', 'IT', 'kiran@example.com', '2025-06-18'),
(5, 'Meera Iyer', 'IT', 'meera@example.com', '2025-06-20'),
(6, 'Arjun Rao', 'MECH', 'arjun@example.com', '2025-06-22'),
(7, 'Nisha Thomas', 'CSE', 'nisha@example.com', '2025-06-25'),
(8, 'Dev Kumar', 'ECE', 'dev@example.com', '2025-06-28'),
(9, 'Sara Khan', 'MBA', 'sara@example.com', '2025-07-01'),
(10, 'Ishan Verma', 'CIVIL', 'ishan@example.com', '2025-07-05');

-- 2. Insert 5 courses
INSERT INTO course
(course_id, course_name, category, course_fee)
VALUES
(1, 'Java Programming', 'Programming', 12000.00),
(2, 'SQL Database Management', 'Database', 5000.00),
(3, 'Python for Data Science', 'Programming', 8000.00),
(4, 'Cloud Computing', 'Cloud', 15000.00),
(5, 'Cyber Security', 'Security', 24000.00);

-- 3. Insert 15 enrollments
INSERT INTO enrollment
(enrollment_id, student_id, course_id, enrollment_date, status)
VALUES
(1, 1, 1, '2026-01-10', 'COMPLETED'),
(2, 1, 2, '2026-01-12', 'ENROLLED'),
(3, 2, 1, '2026-01-15', 'COMPLETED'),
(4, 2, 3, '2026-02-01', 'ENROLLED'),
(5, 3, 2, '2026-02-03', 'COMPLETED'),
(6, 3, 4, '2026-02-05', 'COMPLETED'),
(7, 4, 1, '2026-02-10', 'COMPLETED'),
(8, 4, 5, '2026-02-12', 'ENROLLED'),
(9, 5, 3, '2026-03-01', 'COMPLETED'),
(10, 5, 4, '2026-03-03', 'COMPLETED'),
(11, 6, 5, '2026-03-08', 'ENROLLED'),
(12, 7, 1, '2026-03-10', 'COMPLETED'),
(13, 7, 2, '2026-03-12', 'ENROLLED'),
(14, 8, 4, '2026-03-15', 'COMPLETED'),
(15, 9, 3, '2026-03-18', 'ENROLLED');

-- 4. Insert 15 corresponding payment records
INSERT INTO payment
(payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES
(1, 1, 12000.00, '2026-01-10', 'SUCCESSFUL'),
(2, 2, 0.00, '2026-01-12', 'PENDING'),
(3, 3, 12000.00, '2026-01-15', 'SUCCESSFUL'),
(4, 4, 3000.00, '2026-02-01', 'FAILED'),
(5, 5, 5000.00, '2026-02-03', 'SUCCESSFUL'),
(6, 6, 15000.00, '2026-02-05', 'SUCCESSFUL'),
(7, 7, 12000.00, '2026-02-10', 'SUCCESSFUL'),
(8, 8, 0.00, '2026-02-12', 'PENDING'),
(9, 9, 8000.00, '2026-03-01', 'SUCCESSFUL'),
(10, 10, 15000.00, '2026-03-03', 'SUCCESSFUL'),
(11, 11, 5000.00, '2026-03-08', 'FAILED'),
(12, 12, 12000.00, '2026-03-10', 'SUCCESSFUL'),
(13, 13, 0.00, '2026-03-12', 'PENDING'),
(14, 14, 15000.00, '2026-03-15', 'SUCCESSFUL'),
(15, 15, 0.00, '2026-03-18', 'PENDING');
