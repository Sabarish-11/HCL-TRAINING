-- Assignment 5: SQL and Database
-- Database: assignment05_student_course_db
-- MySQL 8.0.41

CREATE DATABASE IF NOT EXISTS assignment05_student_course_db;

USE assignment05_student_course_db;


-- 1. STUDENT TABLE
CREATE TABLE IF NOT EXISTS student (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(60) NOT NULL,
    email VARCHAR(120) NOT NULL,
    admission_date DATE NOT NULL,

    CONSTRAINT uq_student_email UNIQUE (email),

    CONSTRAINT chk_student_name
        CHECK (CHAR_LENGTH(TRIM(student_name)) > 0)
) ENGINE=InnoDB;


-- 2. COURSE TABLE
CREATE TABLE IF NOT EXISTS course (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(60) NOT NULL,
    course_fee DECIMAL(10,2) NOT NULL,

    CONSTRAINT chk_course_fee
        CHECK (course_fee >= 0),

    CONSTRAINT chk_course_name
        CHECK (CHAR_LENGTH(TRIM(course_name)) > 0)
) ENGINE=InnoDB;


-- 3. ENROLLMENT TABLE
CREATE TABLE IF NOT EXISTS enrollment (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    score DECIMAL(5,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ENROLLED',

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id)
        REFERENCES student(student_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id)
        REFERENCES course(course_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id),

    CONSTRAINT chk_enrollment_score
        CHECK (score BETWEEN 0 AND 100),

    CONSTRAINT chk_enrollment_status
        CHECK (status IN ('ENROLLED', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB;


-- Verify the three tables
SHOW TABLES;
