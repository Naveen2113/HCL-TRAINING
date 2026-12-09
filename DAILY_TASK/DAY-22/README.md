# Day 22 – Database Transactions

## Overview

This task focuses on understanding and implementing database transactions using MySQL.

The practical exercises demonstrate how transactions maintain data consistency, handle failures, and protect concurrent database operations.

## Topics Covered

- ACID properties
- START TRANSACTION
- COMMIT
- ROLLBACK
- SAVEPOINT
- AUTOCOMMIT
- Lost Update Problem
- SELECT FOR UPDATE
- Two-session concurrency
- Transaction handling in an LMS enrollment example

## Tools Used

- MySQL
- MySQL Workbench
- SQL

## Project Structure

```text
DAY-22/
│
├── transactions.sql
├── README.md
│
└── screenshots/
    ├── 01-bank-accounts.png
    ├── 02-transaction-commit.png
    ├── 03-transaction-rollback.png
    ├── 04-savepoint.png
    ├── 05-autocommit.png
    ├── 06-session-1.png
    ├── 07-session-2.png
    ├── 08-select-for-update.png
    └── 09-project-transaction.png
```

## 1. ACID Properties

ACID represents the four important properties of database transactions.

| Property | Description |
|---|---|
| Atomicity | All operations succeed or none are applied |
| Consistency | Data remains valid after a transaction |
| Isolation | Concurrent transactions are handled safely |
| Durability | Committed changes remain permanently saved |

## 2. Bank Transfer Using COMMIT

Created a bank accounts table with two accounts.

| Account Holder | Initial Balance |
|---|---:|
| Arun | 10000.00 |
| Kumar | 5000.00 |

Transferred 2000 from Arun to Kumar using a transaction.

**Final result:**

| Account Holder | Balance |
|---|---:|
| Arun | 8000.00 |
| Kumar | 7000.00 |

The COMMIT command permanently saved the transaction.

## 3. ROLLBACK Demonstration

Started a transaction and deducted 3000 from Arun's account.

Before committing, executed ROLLBACK.

The deduction was cancelled, and the original account balance was restored.

This demonstrated transaction recovery and data consistency.

## 4. SAVEPOINT Demonstration

Created a SAVEPOINT after the first account update.

Performed another update and used ROLLBACK TO SAVEPOINT to cancel only the second update.

The first update remained available and was committed successfully.

## 5. AUTOCOMMIT

Checked the MySQL autocommit setting and tested both enabled and disabled modes.

- Disabled AUTOCOMMIT.
- Performed an account balance update.
- Executed ROLLBACK.
- Verified that the original balance was restored.
- Enabled AUTOCOMMIT again.

## 6. Lost Update Problem

Used two separate MySQL Workbench sessions to demonstrate a concurrency issue.

Two users read the same account balance before performing updates.

User A withdrew 1000, and User B withdrew 500 using the previously read balance.

The second update overwrote the first update.

**Expected balance:** 5500.00

**Incorrect actual balance:** 6500.00

This demonstrated the Lost Update problem.

## 7. Fixing Lost Update Using SELECT FOR UPDATE

Used SELECT FOR UPDATE to lock the account row during a transaction.

Session 1 withdrew 1000 while holding the row lock.

Session 2 waited until Session 1 committed its transaction.

Session 2 then read the updated balance and withdrew 500.

**Final result:**

| Account Holder | Balance |
|---|---:|
| Arun | 5500.00 |
| Kumar | 7000.00 |

Both withdrawals were successfully applied without overwriting each other's updates.

## 8. Project Transaction – LMS Enrollment

Designed a transaction example for a Learning Management System.

The transaction demonstrates:

- Checking course seat availability.
- Preventing duplicate student enrollment.
- Locking the course row using SELECT FOR UPDATE.
- Registering a student.
- Updating available seats.
- Committing the enrollment transaction.

This is an illustrative transaction design for the LMS domain.

## 9. Screenshots

The screenshots folder contains practical execution evidence for:

1. Bank accounts table creation.
2. Successful bank transfer using COMMIT.
3. ROLLBACK demonstration.
4. SAVEPOINT demonstration.
5. AUTOCOMMIT demonstration.
6. First MySQL session.
7. Second MySQL session.
8. SELECT FOR UPDATE concurrency fix.
9. LMS project transaction.

## 10. Learning Outcomes

After completing this task, I learned:

- How database transactions work.
- How to use COMMIT and ROLLBACK.
- How SAVEPOINT helps with partial rollback.
- How AUTOCOMMIT affects database operations.
- How concurrent transactions can cause lost updates.
- How SELECT FOR UPDATE protects records during concurrent updates.
- How transactions help maintain consistency in an application.

## Conclusion

Successfully completed the MySQL Transactions practical exercises.

Demonstrated successful commits, rollback recovery, savepoints, autocommit behavior, and concurrency control using two MySQL sessions.

The exercises helped me understand how transactions maintain database consistency and prevent incorrect updates in multi-user applications.
