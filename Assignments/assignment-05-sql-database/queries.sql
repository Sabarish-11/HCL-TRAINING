-- Assignment 5: SQL and Database
-- MySQL 8.0.41

USE assignment05_student_course_db;


-- 1. WHERE: Students belonging to CSE department
SELECT *
FROM student
WHERE department = 'CSE';


-- 2. IN: Students belonging to CSE or ECE departments
SELECT
    student_id,
    student_name,
    department
FROM student
WHERE department IN ('CSE', 'ECE')
ORDER BY department, student_name;


-- 3. BETWEEN: Courses with fees between Rs. 5,000 and Rs. 12,000
SELECT
    course_id,
    course_name,
    course_fee
FROM course
WHERE course_fee BETWEEN 5000 AND 12000
ORDER BY course_fee;


-- 4. LIKE: Search students whose names start with A
SELECT
    student_id,
    student_name,
    department
FROM student
WHERE student_name LIKE 'A%';


-- 5. INNER JOIN: Display students and their enrolled courses
SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.enrollment_date,
    e.score,
    e.status
FROM student AS s
INNER JOIN enrollment AS e
    ON s.student_id = e.student_id
INNER JOIN course AS c
    ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_name;


-- 6. LEFT JOIN: Display all students, including those
-- who have not enrolled in any course
SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.enrollment_date,
    e.score
FROM student AS s
LEFT JOIN enrollment AS e
    ON s.student_id = e.student_id
LEFT JOIN course AS c
    ON e.course_id = c.course_id
ORDER BY s.student_id, e.enrollment_id;


-- 7. GROUP BY, HAVING, COUNT and AVG:
-- Course-wise enrollment and average score report
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_students,
    ROUND(AVG(e.score), 2) AS average_score
FROM course AS c
LEFT JOIN enrollment AS e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 2
ORDER BY average_score DESC;


-- 8. Complete course-wise report without filtering
SELECT
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments,
    ROUND(AVG(e.score), 2) AS average_score
FROM course AS c
LEFT JOIN enrollment AS e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;
