-- Assessment 2: Online Course Enrollment and Analytics
-- Database: MySQL 8.0.41

USE assessment2_course_enrollment;


-- 1. Retrieve students from a particular department (WHERE)
SELECT
    student_id,
    student_name,
    department,
    email
FROM student
WHERE department = 'CSE'
ORDER BY student_name;


-- 2. Courses with fees between Rs. 5,000 and Rs. 20,000 (BETWEEN)
SELECT
    course_id,
    course_name,
    category,
    course_fee
FROM course
WHERE course_fee BETWEEN 5000 AND 20000
ORDER BY course_fee;


-- 3. Students enrolled in multiple courses (INNER JOIN)
SELECT
    s.student_id,
    s.student_name,
    COUNT(DISTINCT e.course_id) AS total_courses
FROM student AS s
INNER JOIN enrollment AS e
    ON e.student_id = s.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(DISTINCT e.course_id) > 1
ORDER BY s.student_id;


-- 4. Display all students, including those without enrollment (LEFT JOIN)
SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.enrollment_date,
    e.status AS enrollment_status
FROM student AS s
LEFT JOIN enrollment AS e
    ON e.student_id = s.student_id
LEFT JOIN course AS c
    ON c.course_id = e.course_id
ORDER BY s.student_id, e.enrollment_id;


-- 5. Course-wise enrollment report (GROUP BY and COUNT)
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM course AS c
LEFT JOIN enrollment AS e
    ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
ORDER BY total_enrollments DESC, c.course_id;


-- 6. Courses having more than three enrollments (HAVING)
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM course AS c
INNER JOIN enrollment AS e
    ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3
ORDER BY total_enrollments DESC;


-- 7. Total revenue from successful payments (SUM)
SELECT
    COALESCE(SUM(amount), 0.00) AS total_revenue
FROM payment
WHERE payment_status = 'SUCCESSFUL';


-- 8. Create a view for student, course and payment information
CREATE OR REPLACE VIEW vw_student_course_payment AS
SELECT
    s.student_name,
    c.course_name,
    e.enrollment_date,
    p.payment_status
FROM enrollment AS e
INNER JOIN student AS s
    ON s.student_id = e.student_id
INNER JOIN course AS c
    ON c.course_id = e.course_id
LEFT JOIN payment AS p
    ON p.enrollment_id = e.enrollment_id;


-- Retrieve data from the view
SELECT *
FROM vw_student_course_payment
ORDER BY enrollment_date, student_name;


-- 9. Verify the student enrollment index created in schema.sql
SHOW INDEX FROM enrollment
WHERE Key_name = 'idx_enrollment_student_id';


-- Check the query execution plan using the index
EXPLAIN
SELECT
    enrollment_id,
    student_id,
    course_id,
    enrollment_date,
    status
FROM enrollment
WHERE student_id = 1;


-- 10. Students who enrolled but have not completed payment
SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.enrollment_date,
    e.status AS enrollment_status,
    p.amount,
    p.payment_status
FROM enrollment AS e
INNER JOIN student AS s
    ON s.student_id = e.student_id
INNER JOIN course AS c
    ON c.course_id = e.course_id
LEFT JOIN payment AS p
    ON p.enrollment_id = e.enrollment_id
WHERE p.payment_status IS NULL
   OR p.payment_status <> 'SUCCESSFUL'
ORDER BY s.student_id, e.enrollment_id;
