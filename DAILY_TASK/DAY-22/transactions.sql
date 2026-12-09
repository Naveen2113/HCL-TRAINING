
-- ============================================================
-- DAY 22: DATABASE TRANSACTIONS
-- HCL Training - MySQL
-- Topics: ACID, COMMIT, ROLLBACK, SAVEPOINT,
-- AUTOCOMMIT, Lost Update, SELECT FOR UPDATE
-- ============================================================

CREATE DATABASE IF NOT EXISTS day22_transactions;
USE day22_transactions;

-- ============================================================
-- 1. CREATE BANK ACCOUNTS TABLE
-- ============================================================

CREATE TABLE IF NOT EXISTS bank_accounts (
    account_id INT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_balance CHECK (balance >= 0)
) ENGINE = InnoDB;

INSERT IGNORE INTO bank_accounts
(account_id, account_holder, balance)
VALUES
(101, 'Arun', 10000.00),
(102, 'Kumar', 5000.00);

-- Verify bank accounts
SELECT * FROM bank_accounts;


-- ============================================================
-- 2. BANK TRANSFER USING COMMIT
-- Transfer Rs. 2000 from Arun to Kumar
-- ============================================================

START TRANSACTION;

UPDATE bank_accounts
SET balance = balance - 2000
WHERE account_id = 101
AND balance >= 2000;

UPDATE bank_accounts
SET balance = balance + 2000
WHERE account_id = 102;

COMMIT;

-- Verify committed transaction
SELECT * FROM bank_accounts;


-- ============================================================
-- 3. ROLLBACK DEMONSTRATION
-- Debit Arun and cancel the transaction
-- ============================================================

START TRANSACTION;

UPDATE bank_accounts
SET balance = balance - 3000
WHERE account_id = 101;

-- Check temporary balance before rollback
SELECT * FROM bank_accounts;

ROLLBACK;

-- Verify original balance is restored
SELECT * FROM bank_accounts;


-- ============================================================
-- 4. SAVEPOINT DEMONSTRATION
-- ============================================================

START TRANSACTION;

-- First operation
UPDATE bank_accounts
SET balance = balance - 1000
WHERE account_id = 101;

-- Create savepoint
SAVEPOINT after_debit;

-- Second operation
UPDATE bank_accounts
SET balance = balance - 500
WHERE account_id = 102;

-- Check temporary balances
SELECT * FROM bank_accounts;

-- Undo only the second operation
ROLLBACK TO SAVEPOINT after_debit;

-- Verify partial rollback
SELECT * FROM bank_accounts;

-- Save remaining transaction
COMMIT;

-- Verify final balances
SELECT * FROM bank_accounts;


-- ============================================================
-- 5. AUTOCOMMIT DEMONSTRATION
-- ============================================================

-- Check current autocommit setting
SELECT @@autocommit;

-- Disable autocommit
SET autocommit = 0;

SELECT @@autocommit;

-- Perform an update
START TRANSACTION;

UPDATE bank_accounts
SET balance = balance - 500
WHERE account_id = 101;

-- Check temporary change
SELECT * FROM bank_accounts;

-- Cancel the update
ROLLBACK;

-- Verify original balance
SELECT * FROM bank_accounts;

-- Restore autocommit
SET autocommit = 1;

SELECT @@autocommit;


-- ============================================================
-- 6. LOST UPDATE DEMONSTRATION
-- IMPORTANT: USE TWO MYSQL WORKBENCH SESSIONS
-- ============================================================

-- Reset Arun's balance before this experiment.
-- Run once in either session, with no other transaction active.

UPDATE bank_accounts
SET balance = 7000
WHERE account_id = 101;

-- SESSION 1: USER A
-- Execute the following in Session 1.

-- START TRANSACTION;
-- SELECT balance FROM bank_accounts
-- WHERE account_id = 101;
-- Result: 7000

-- SESSION 2: USER B
-- Execute the following in Session 2.

-- START TRANSACTION;
-- SELECT balance FROM bank_accounts
-- WHERE account_id = 101;
-- Result: 7000

-- SESSION 1: USER A
-- UPDATE bank_accounts
-- SET balance = 6000
-- WHERE account_id = 101;
--
-- COMMIT;

-- SESSION 2: USER B
-- UPDATE bank_accounts
-- SET balance = 6500
-- WHERE account_id = 101;
--
-- COMMIT;

-- Verify lost update
SELECT * FROM bank_accounts;

-- Expected Arun balance: 6500
-- Correct balance should have been: 5500


-- ============================================================
-- 7. FIX LOST UPDATE USING SELECT FOR UPDATE
-- IMPORTANT: USE TWO MYSQL WORKBENCH SESSIONS
-- ============================================================

-- STEP 1: Reset Arun's balance to 7000.
-- Run once before beginning the experiment.

UPDATE bank_accounts
SET balance = 7000
WHERE account_id = 101;


-- SESSION 1: USER A
-- Execute in Session 1:

-- START TRANSACTION;
--
-- SELECT balance
-- FROM bank_accounts
-- WHERE account_id = 101
-- FOR UPDATE;
--
-- UPDATE bank_accounts
-- SET balance = balance - 1000
-- WHERE account_id = 101;
--
-- Do not commit yet.


-- SESSION 2: USER B
-- Execute in Session 2 while Session 1
-- is still holding the row lock:

-- START TRANSACTION;
--
-- SELECT balance
-- FROM bank_accounts
-- WHERE account_id = 101
-- FOR UPDATE;
--
-- This query waits for Session 1.


-- BACK TO SESSION 1:
-- Execute:

-- COMMIT;


-- BACK TO SESSION 2:
-- The SELECT FOR UPDATE now returns 6000.
-- Execute:

-- UPDATE bank_accounts
-- SET balance = balance - 500
-- WHERE account_id = 101;
--
-- COMMIT;


-- Verify corrected result
SELECT * FROM bank_accounts;

-- Expected Arun balance: 5500
-- Expected Kumar balance: 7000


-- ============================================================
-- 8. PROJECT TRANSACTION EXAMPLE
-- LMS COURSE ENROLLMENT
-- ============================================================

CREATE DATABASE IF NOT EXISTS day22_lms_demo;
USE day22_lms_demo;

CREATE TABLE IF NOT EXISTS lms_courses (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    available_seats INT NOT NULL,
    CONSTRAINT chk_available_seats
        CHECK (available_seats >= 0)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS lms_enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_student_course (student_id, course_id),
    FOREIGN KEY (course_id) REFERENCES lms_courses(course_id)
) ENGINE = InnoDB;

INSERT IGNORE INTO lms_courses
(course_id, course_name, available_seats)
VALUES
(201, 'Database Management System', 30);

-- Check course details
SELECT * FROM lms_courses;

-- Begin enrollment transaction
START TRANSACTION;

-- Lock the course row to prevent simultaneous
-- enrollment operations from exceeding capacity.
SELECT available_seats
FROM lms_courses
WHERE course_id = 201
FOR UPDATE;

-- Insert enrollment only if a seat is available
-- and the student is not already enrolled.
INSERT INTO lms_enrollments (student_id, course_id)
SELECT 1001, 201
FROM lms_courses
WHERE course_id = 201
AND available_seats > 0
AND NOT EXISTS (
    SELECT 1
    FROM lms_enrollments
    WHERE student_id = 1001
    AND course_id = 201
);

-- Reduce available seats only if enrollment succeeded.
UPDATE lms_courses
SET available_seats = available_seats - 1
WHERE course_id = 201
AND ROW_COUNT() >= 0
AND EXISTS (
    SELECT 1
    FROM lms_enrollments
    WHERE student_id = 1001
    AND course_id = 201
);

-- Verify enrollment
SELECT * FROM lms_enrollments;

SELECT * FROM lms_courses;

-- Save the transaction
COMMIT;

-- Final verification
SELECT * FROM lms_courses;
SELECT * FROM lms_enrollments;

-- ============================================================
-- END OF DAY 22 TRANSACTIONS LAB
-- ============================================================
