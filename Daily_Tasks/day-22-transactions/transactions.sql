
-- =====================================================
-- Day 22: Transactions
-- Module 5 | Week 4 | Sprint 2
-- Database: MySQL 8.0.41
-- =====================================================


-- =====================================================
-- 1. Create and select the lab database
-- =====================================================

CREATE DATABASE IF NOT EXISTS day22_transactions_lab;

USE day22_transactions_lab;


-- =====================================================
-- 2. Create bank accounts table
-- =====================================================

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL,
    CONSTRAINT chk_balance_nonnegative CHECK (balance >= 0)
);


-- =====================================================
-- 3. Insert sample accounts
-- Run only when the sample accounts do not already exist.
-- =====================================================

INSERT INTO accounts (account_id, account_holder, balance)
VALUES
    (101, 'Arun', 5000.00),
    (102, 'Priya', 3000.00),
    (103, 'Rahul', 2000.00)
ON DUPLICATE KEY UPDATE
    account_id = VALUES(account_id);


-- =====================================================
-- 4. Verify initial account balances
-- =====================================================

SELECT
    account_id,
    account_holder,
    balance
FROM accounts
ORDER BY account_id;


-- =====================================================
-- 5. Successful Bank Transfer using COMMIT
-- Transfer 1000 from Arun to Priya
-- =====================================================

START TRANSACTION;

-- Debit Arun only if sufficient balance exists.
UPDATE accounts
SET balance = balance - 1000.00
WHERE account_id = 101
  AND balance >= 1000.00;

-- Credit Priya.
UPDATE accounts
SET balance = balance + 1000.00
WHERE account_id = 102;

-- Commit the transfer.
COMMIT;


-- Verify committed balances.
SELECT
    account_id,
    account_holder,
    balance
FROM accounts
ORDER BY account_id;


-- =====================================================
-- 6. Bank Transfer with Forced Failure and ROLLBACK
-- Transfer 500 from Arun to Rahul.
-- The CHECK constraint violation forces a failure.
-- =====================================================

START TRANSACTION;

-- Step 1: Debit Arun.
UPDATE accounts
SET balance = balance - 500.00
WHERE account_id = 101;

-- Step 2: Credit Rahul.
UPDATE accounts
SET balance = balance + 500.00
WHERE account_id = 103;

-- Step 3: Force a CHECK constraint violation.
-- This statement must fail because balance cannot be negative.
UPDATE accounts
SET balance = -1.00
WHERE account_id = 103;

-- Step 4: After the expected error, execute ROLLBACK separately.
-- ROLLBACK;


-- Step 5: Verify that all balances are restored.
SELECT
    account_id,
    account_holder,
    balance
FROM accounts
ORDER BY account_id;


-- =====================================================
-- 7. SAVEPOINT Demonstration
-- Transfer 200 from Arun to Rahul.
-- Roll back only the optional adjustment.
-- =====================================================

START TRANSACTION;

-- Perform the main transfer.
UPDATE accounts
SET balance = balance - 200.00
WHERE account_id = 101;

UPDATE accounts
SET balance = balance + 200.00
WHERE account_id = 103;

-- Mark the successful transfer.
SAVEPOINT transfer_completed;

-- Perform an optional adjustment.
UPDATE accounts
SET balance = balance + 500.00
WHERE account_id = 103;

-- Undo only the optional adjustment.
ROLLBACK TO SAVEPOINT transfer_completed;

-- Commit the main transfer.
COMMIT;


-- Verify balances.
SELECT
    account_id,
    account_holder,
    balance
FROM accounts
ORDER BY account_id;


-- =====================================================
-- 8. CONCURRENCY DEMONSTRATIONS
-- Requires TWO independent MySQL sessions.
-- =====================================================


-- -----------------------------------------------------
-- 8A. LOST UPDATE DEMONSTRATION
-- Starting balance of Arun: 3800.00
-- -----------------------------------------------------

-- SESSION A:
-- 1. Start a transaction and read the balance.
-- 2. Keep the transaction open.

-- START TRANSACTION;
-- SELECT balance
-- FROM accounts
-- WHERE account_id = 101;
-- Expected: 3800.00


-- SESSION B:
-- 1. Start a transaction and read the same balance.
-- 2. Keep the transaction open.

-- START TRANSACTION;
-- SELECT balance
-- FROM accounts
-- WHERE account_id = 101;
-- Expected: 3800.00


-- SESSION A:
-- Update using the previously read absolute value.

-- UPDATE accounts
-- SET balance = 3900.00
-- WHERE account_id = 101;
-- COMMIT;


-- SESSION B:
-- Update using its stale previously read value.

-- UPDATE accounts
-- SET balance = 3750.00
-- WHERE account_id = 101;
-- COMMIT;


-- Verify the lost update.
-- Expected final balance: 3750.00
-- Correct balance should have been 3850.00.

-- SELECT account_id, account_holder, balance
-- FROM accounts
-- WHERE account_id = 101;


-- -----------------------------------------------------
-- 8B. PREVENTING LOST UPDATES WITH SELECT FOR UPDATE
-- Starting balance restored to 3800.00 before the test.
-- -----------------------------------------------------

-- SESSION A:
-- Start a transaction and lock Arun's account row.

-- START TRANSACTION;
-- SELECT balance
-- FROM accounts
-- WHERE account_id = 101
-- FOR UPDATE;
-- Expected: 3800.00


-- SESSION B:
-- Start a transaction and request the same row lock.

-- START TRANSACTION;
-- SELECT balance
-- FROM accounts
-- WHERE account_id = 101
-- FOR UPDATE;

-- This query waits while Session A holds the row lock.


-- SESSION A:
-- Apply a relative balance update and commit.

-- UPDATE accounts
-- SET balance = balance + 100.00
-- WHERE account_id = 101;
-- COMMIT;


-- SESSION B:
-- Its waiting SELECT completes after Session A commits.
-- It reads the latest committed balance: 3900.00.
--
-- Apply the second relative update and commit.

-- UPDATE accounts
-- SET balance = balance - 50.00
-- WHERE account_id = 101;
-- COMMIT;


-- Verify the final balance.
-- Expected: 3850.00

-- SELECT account_id, account_holder, balance
-- FROM accounts
-- WHERE account_id = 101;


-- -----------------------------------------------------
-- 8C. SESSION INFORMATION
-- Run separately in each MySQL session.
-- -----------------------------------------------------

-- SELECT CONNECTION_ID();


-- =====================================================
-- 9. Transaction Settings and Isolation-Level Awareness
-- =====================================================

-- Check whether autocommit is enabled.
SELECT @@autocommit AS autocommit_status;

-- Check the current transaction isolation level.
SELECT @@transaction_isolation AS isolation_level;

-- Check both settings together.
SELECT
    @@autocommit AS autocommit_status,
    @@transaction_isolation AS isolation_level;


-- ACID properties:
--
-- Atomicity:
-- All transaction operations succeed or none do.
--
-- Consistency:
-- Transactions preserve database constraints.
--
-- Isolation:
-- Concurrent transactions are controlled.
--
-- Durability:
-- Committed changes are permanent.


-- Common isolation levels:
--
-- READ UNCOMMITTED
-- READ COMMITTED
-- REPEATABLE READ
-- SERIALIZABLE


-- Common concurrency problems:
--
-- Dirty read:
-- Reading another transaction's uncommitted data.
--
-- Non-repeatable read:
-- Reading different values for the same row.
--
-- Phantom read:
-- Repeating a query returns additional or missing rows.


-- =====================================================
-- END OF DAY 22 TRANSACTIONS LAB
-- =====================================================
