-- ============================================================
-- File: 07_transactions.sql
-- Project: ASSIGNMENT-5-SQL-DATABASE
-- Description: Demonstrates START TRANSACTION, COMMIT, and ROLLBACK
--              using an isolated test database (transaction_demo_db)
--              so the main student_course_db data is never affected.
-- ============================================================

-- Create an isolated test database for transaction demonstrations
CREATE DATABASE IF NOT EXISTS transaction_demo_db;
USE transaction_demo_db;

-- Create an InnoDB table (InnoDB supports ACID transactions)
DROP TABLE IF EXISTS student_wallet;

CREATE TABLE student_wallet (
    account_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    balance      DECIMAL(10, 2) NOT NULL
) ENGINE=InnoDB;

-- Insert initial sample data (auto-committed)
INSERT INTO student_wallet (student_name, balance) VALUES
('Aarav Sharma', 10000.00),
('Ananya Reddy', 15000.00);

-- View initial state before any transactions
SELECT * FROM student_wallet;

-- ============================================================
-- DEMO 1: COMMIT (Permanently saving changes)
-- ============================================================
START TRANSACTION;

-- Deduct 2000 from Aarav Sharma and add a new student account
UPDATE student_wallet
SET balance = balance - 2000.00
WHERE account_id = 1;

INSERT INTO student_wallet (student_name, balance)
VALUES ('Kiran Verma', 5000.00);

-- Commit the transaction to permanently save both changes
COMMIT;

-- Verify: Aarav's balance is now 8000.00 and Kiran Verma exists
SELECT * FROM student_wallet;

-- ============================================================
-- DEMO 2: ROLLBACK (Cancelling uncommitted changes)
-- ============================================================
START TRANSACTION;

-- Deduct 3000 from Ananya Reddy and insert a temporary record
UPDATE student_wallet
SET balance = balance - 3000.00
WHERE account_id = 2;

INSERT INTO student_wallet (student_name, balance)
VALUES ('Temp Student', 1000.00);

-- Preview uncommitted changes inside the current transaction
SELECT * FROM student_wallet;

-- Rollback cancels all changes made since START TRANSACTION
ROLLBACK;

-- Verify: Ananya's balance is still 15000.00 and Temp Student is gone
SELECT * FROM student_wallet;
