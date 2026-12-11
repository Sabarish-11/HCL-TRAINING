-- Assignment 5: Transaction Demonstration
-- MySQL 8.0.41
-- Separate test database

CREATE DATABASE IF NOT EXISTS assignment05_transaction_test_db;

USE assignment05_transaction_test_db;

-- Create test table
CREATE TABLE IF NOT EXISTS transaction_demo (
    demo_id INT PRIMARY KEY,
    description VARCHAR(100) NOT NULL,
    amount DECIMAL(10,2) NOT NULL
) ENGINE=InnoDB;

-- Reset test data so the script can be executed again
DELETE FROM transaction_demo;

-- Insert baseline record outside the transaction
INSERT INTO transaction_demo
(demo_id, description, amount)
VALUES
(1, 'Baseline Record', 100.00);

-- Display initial data
SELECT * FROM transaction_demo;


-- TRANSACTION 1: Demonstrate COMMIT
START TRANSACTION;

INSERT INTO transaction_demo
(demo_id, description, amount)
VALUES
(2, 'Committed Record', 250.00);

COMMIT;

-- Verify committed record
SELECT * FROM transaction_demo;


-- TRANSACTION 2: Demonstrate ROLLBACK
START TRANSACTION;

UPDATE transaction_demo
SET amount = 999.00
WHERE demo_id = 1;

DELETE FROM transaction_demo
WHERE demo_id = 2;

INSERT INTO transaction_demo
(demo_id, description, amount)
VALUES
(3, 'Temporary Record', 500.00);

-- Display temporary changes before rollback
SELECT * FROM transaction_demo;

ROLLBACK;

-- Verify that original committed data is restored
SELECT * FROM transaction_demo;
