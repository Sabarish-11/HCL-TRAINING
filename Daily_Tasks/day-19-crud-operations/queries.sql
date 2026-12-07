-- Day 19: CRUD Operations
-- SQL filtering and sorting practice
-- Database: day19_crud_practice

USE day19_crud_practice;

-- 1. Employees earning more than 70000
SELECT *
FROM employees
WHERE salary > 70000;

-- 2. Employees earning between 50000 and 70000
SELECT *
FROM employees
WHERE salary BETWEEN 50000 AND 70000;

-- 3. Employees whose first name starts with A
SELECT *
FROM employees
WHERE first_name LIKE 'A%';

-- 4. Employees in departments 1, 3, and 5
SELECT *
FROM employees
WHERE department_id IN (1, 3, 5);

-- 5. Display active employees
SELECT *
FROM employees
WHERE is_active = TRUE;

-- 6. Employees hired between 2021 and 2022
SELECT *
FROM employees
WHERE hire_date BETWEEN '2021-01-01' AND '2022-12-31';

-- 7. Employees whose first name ends with a
SELECT *
FROM employees
WHERE first_name LIKE '%a';

-- 8. Employees without an assigned department
SELECT *
FROM employees
WHERE department_id IS NULL;

-- 9. Display employees by salary, highest first
SELECT *
FROM employees
ORDER BY salary DESC;

-- 10. Display the five earliest-hired employees
SELECT *
FROM employees
ORDER BY hire_date ASC
LIMIT 5;

-- 11. Display the three highest-paid employees
SELECT *
FROM employees
ORDER BY salary DESC
LIMIT 3;

-- 12. Active employees earning at least 70000
SELECT *
FROM employees
WHERE is_active = TRUE
  AND salary >= 70000
ORDER BY salary DESC;

-- Additional verification: employee count
SELECT COUNT(*) AS total_employees
FROM employees;

-- Additional verification: department-wise employee count
SELECT
    d.department_name,
    COUNT(e.employee_id) AS employee_count
FROM departments d
LEFT JOIN employees e
    ON d.department_id = e.department_id
GROUP BY d.department_id, d.department_name
ORDER BY d.department_id;

-- Safe UPDATE and DELETE transaction demonstration
-- ROLLBACK restores the original records

START TRANSACTION;

UPDATE employees
SET salary = salary + 5000
WHERE employee_id = 1;

DELETE FROM employees
WHERE employee_id = 30;

-- Verify temporary changes
SELECT employee_id, first_name, salary
FROM employees
WHERE employee_id IN (1, 30);

ROLLBACK;

-- Verify original records are restored
SELECT employee_id, first_name, salary
FROM employees
WHERE employee_id IN (1, 30);
