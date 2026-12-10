-- ============================================================================
-- File: 07_transactions.sql
-- Project: Online Course Enrollment and Analytics Management System
-- Description: Demonstrates InnoDB transaction management using COMMIT
--              and ROLLBACK.
-- Target DBMS: MySQL 8.0
-- ============================================================================

USE online_course_enrollment;

-- ============================================================================
-- Example 1: COMMIT Demonstration
-- Updates a pending payment (payment_id = 403) to Successful and commits.
-- ============================================================================

-- 1. Start a transaction
START TRANSACTION;

-- 2. Update an existing pending payment
UPDATE payments
SET payment_status = 'Successful',
    payment_date   = '2024-09-20'
WHERE payment_id = 403;

-- 3. Verify the modification inside the transaction
SELECT
    payment_id,
    enrollment_id,
    amount,
    payment_date,
    payment_status
FROM payments
WHERE payment_id = 403;

-- 4. Execute COMMIT to make the change permanent
COMMIT;

-- 5. Verify the committed result
SELECT
    payment_id,
    enrollment_id,
    amount,
    payment_date,
    payment_status
FROM payments
WHERE payment_id = 403;

-- ============================================================================
-- Example 2: ROLLBACK Demonstration
-- Temporarily updates payment_id = 410 amount, displays it, then rolls back.
-- ============================================================================

-- 1. Start another transaction
START TRANSACTION;

-- 2. Update an existing payment amount
UPDATE payments
SET amount = 12500.00
WHERE payment_id = 410;

-- 3. Display the temporary updated value
SELECT
    payment_id,
    enrollment_id,
    amount,
    payment_date,
    payment_status
FROM payments
WHERE payment_id = 410;

-- 4. Execute ROLLBACK to undo the change
ROLLBACK;

-- 5. Verify that the original value (15000.00) is restored
SELECT
    payment_id,
    enrollment_id,
    amount,
    payment_date,
    payment_status
FROM payments
WHERE payment_id = 410;
