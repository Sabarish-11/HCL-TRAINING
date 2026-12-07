-- Day 19: CRUD Operations
-- Seed data: 5 departments and 30 employees

USE day19_crud_practice;

-- Insert departments
INSERT INTO departments
    (department_id, department_name, location)
VALUES
    (1, 'Engineering', 'Bengaluru'),
    (2, 'Human Resources', 'Chennai'),
    (3, 'Finance', 'Hyderabad'),
    (4, 'Marketing', 'Mumbai'),
    (5, 'Sales', 'Pune');

-- Insert employees
INSERT INTO employees
    (employee_id, first_name, last_name, email, salary, hire_date, department_id, is_active)
VALUES
    (1, 'Aarav', 'Sharma', 'aarav.sharma@example.com', 75000.00, '2022-01-15', 1, TRUE),
    (2, 'Ananya', 'Patel', 'ananya.patel@example.com', 82000.00, '2021-03-20', 1, TRUE),
    (3, 'Arjun', 'Reddy', 'arjun.reddy@example.com', 65000.00, '2023-06-10', 1, TRUE),
    (4, 'Priya', 'Kumar', 'priya.kumar@example.com', 55000.00, '2022-08-12', 2, TRUE),
    (5, 'Aisha', 'Khan', 'aisha.khan@example.com', 48000.00, '2024-02-01', 2, TRUE),
    (6, 'Rahul', 'Verma', 'rahul.verma@example.com', 60000.00, '2020-11-25', 2, FALSE),
    (7, 'Sneha', 'Iyer', 'sneha.iyer@example.com', 90000.00, '2019-05-18', 3, TRUE),
    (8, 'Amit', 'Gupta', 'amit.gupta@example.com', 72000.00, '2021-09-30', 3, TRUE),
    (9, 'Kavya', 'Nair', 'kavya.nair@example.com', 68000.00, '2023-04-14', 3, FALSE),
    (10, 'Rohan', 'Mehta', 'rohan.mehta@example.com', 50000.00, '2022-12-05', 4, TRUE),
    (11, 'Anjali', 'Das', 'anjali.das@example.com', 58000.00, '2024-01-22', 4, TRUE),
    (12, 'Vikram', 'Singh', 'vikram.singh@example.com', 62000.00, '2020-07-19', 4, TRUE),
    (13, 'Deepa', 'Rao', 'deepa.rao@example.com', 45000.00, '2023-10-11', 5, TRUE),
    (14, 'Ajay', 'Menon', 'ajay.menon@example.com', 52000.00, '2021-02-28', 5, FALSE),
    (15, 'Meera', 'Joshi', 'meera.joshi@example.com', 78000.00, '2018-06-16', 5, TRUE),
    (16, 'Aditya', 'Kapoor', 'aditya.kapoor@example.com', 95000.00, '2019-08-09', 1, TRUE),
    (17, 'Neha', 'Chopra', 'neha.chopra@example.com', 47000.00, '2022-04-03', 2, TRUE),
    (18, 'Varun', 'Malhotra', 'varun.malhotra@example.com', 88000.00, '2020-01-17', 3, TRUE),
    (19, 'Pooja', 'Bansal', 'pooja.bansal@example.com', 53000.00, '2023-07-27', 4, FALSE),
    (20, 'Karan', 'Desai', 'karan.desai@example.com', 61000.00, '2021-12-13', 5, TRUE),
    (21, 'Akash', 'Mishra', 'akash.mishra@example.com', 70000.00, '2022-05-21', 1, TRUE),
    (22, 'Divya', 'Pillai', 'divya.pillai@example.com', 49000.00, '2024-03-08', 2, TRUE),
    (23, 'Sanjay', 'Rao', 'sanjay.rao@example.com', 85000.00, '2019-11-04', 3, TRUE),
    (24, 'Nisha', 'Thomas', 'nisha.thomas@example.com', 57000.00, '2023-02-19', 4, TRUE),
    (25, 'Abhishek', 'Yadav', 'abhishek.yadav@example.com', 64000.00, '2020-09-23', 5, TRUE),
    (26, 'Ritika', 'Saxena', 'ritika.saxena@example.com', 76000.00, '2021-06-07', 1, FALSE),
    (27, 'Aman', 'Jain', 'aman.jain@example.com', 51000.00, '2022-10-29', 2, TRUE),
    (28, 'Swati', 'Kulkarni', 'swati.kulkarni@example.com', 92000.00, '2018-12-01', 3, TRUE),
    (29, 'Gaurav', 'Arora', 'gaurav.arora@example.com', 59000.00, '2023-09-15', 4, TRUE),
    (30, 'Ishita', 'Roy', 'ishita.roy@example.com', 66000.00, '2024-04-20', 5, TRUE);
