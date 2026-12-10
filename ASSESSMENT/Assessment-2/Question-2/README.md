# Online Course Enrollment and Analytics Management System

## 1. Project Title
**Online Course Enrollment and Analytics Management System** (HCL Training Assessment-2 – Question-2)

## 2. Project Description
This project is a relational SQL database application built for **MySQL 8.0** and **MySQL Workbench**. It models an online course enrollment platform where students register for courses, enrollments are tracked with status constraints and duplicate-prevention rules, and payments are recorded and audited. It also includes analytical queries, views, indexing, and ACID transaction demonstrations (`COMMIT` and `ROLLBACK`).

## 3. Objectives
- Design a normalized relational database (`online_course_enrollment`) using InnoDB tables.
- Enforce data integrity with `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `NOT NULL`, and `CHECK` constraints.
- Populate realistic Indian student, course, enrollment, and payment records.
- Implement core SQL operations: filtering (`WHERE`, `BETWEEN`), `INNER JOIN`, `LEFT JOIN`, and aggregations (`GROUP BY`, `COUNT`, `HAVING`, `SUM`).
- Simplify reporting with a multi-table `VIEW` (`student_course_payment_view`) and optimize lookups with an `INDEX` (`idx_enrollment_student_id`).
- Demonstrate transaction control (`START TRANSACTION`, `COMMIT`, `ROLLBACK`).
- Identify students with pending, failed, or missing payments.

## 4. Technologies Used
- **Database Management System:** MySQL 8.0 (InnoDB Storage Engine)
- **Client / IDE:** MySQL Workbench 8.0
- **Language:** SQL (MySQL 8.0 dialect)

## 5. Database Structure
```text
Question-2/
│
├── README.md
│
├── database/
│   └── online_course_enrollment.sql
│
├── queries/
│   ├── 01_create_tables.sql
│   ├── 02_insert_records.sql
│   ├── 03_basic_queries.sql
│   ├── 04_joins.sql
│   ├── 05_aggregate_queries.sql
│   ├── 06_view_and_index.sql
│   ├── 07_transactions.sql
│   └── 08_pending_payments.sql
│
├── screenshots/
│   └── README.md
│
└── results/
    └── sample-output.md
```

## 6. Table Descriptions

| Table | Purpose | Key Columns & Constraints |
| :--- | :--- | :--- |
| `students` | Stores student profile details | `student_id` (PK), `email` (UNIQUE, NOT NULL), `student_name`, `department`, `admission_date` |
| `courses` | Stores available courses and fees | `course_id` (PK), `course_name`, `category`, `course_fee` (`CHECK (course_fee > 0)`) |
| `enrollments` | Tracks student-course registrations | `enrollment_id` (PK), `student_id` (FK), `course_id` (FK), `UNIQUE(student_id, course_id)`, `CHECK (status IN ('Pending', 'Active', 'Completed'))` |
| `payments` | Tracks payment transactions per enrollment | `payment_id` (PK), `enrollment_id` (FK), `amount` (`CHECK (amount >= 0)`), `payment_date`, `CHECK (payment_status IN ('Pending', 'Successful', 'Failed'))` |

## 7. ER Relationship Explanation

```mermaid
erDiagram
    STUDENTS ||--o{ ENROLLMENTS : registers
    COURSES ||--o{ ENROLLMENTS : contains
    ENROLLMENTS ||--o{ PAYMENTS : has

    STUDENTS {
        INT student_id PK
        VARCHAR student_name
        VARCHAR department
        VARCHAR email UK
        DATE admission_date
    }

    COURSES {
        INT course_id PK
        VARCHAR course_name
        VARCHAR category
        DECIMAL course_fee
    }

    ENROLLMENTS {
        INT enrollment_id PK
        INT student_id FK
        INT course_id FK
        DATE enrollment_date
        VARCHAR status
    }

    PAYMENTS {
        INT payment_id PK
        INT enrollment_id FK
        DECIMAL amount
        DATE payment_date
        VARCHAR payment_status
    }
```

- **Students to Enrollments (1:N):** One student can register for zero, one, or many courses (`ON DELETE CASCADE`, `ON UPDATE CASCADE`).
- **Courses to Enrollments (1:N):** One course can have zero, one, or many enrollments (`ON DELETE RESTRICT`, `ON UPDATE CASCADE`). A composite `UNIQUE (student_id, course_id)` prevents a student from enrolling in the same course twice.
- **Enrollments to Payments (1:N):** Each enrollment can have associated payment records (`ON DELETE CASCADE`, `ON UPDATE CASCADE`).

## 8. SQL Concepts Implemented
- **DDL & Constraints:** `CREATE DATABASE`, `CREATE TABLE`, `PRIMARY KEY`, `FOREIGN KEY` (`ON DELETE`/`ON UPDATE`), `UNIQUE`, `CHECK`, `ENGINE=InnoDB`.
- **DML:** `INSERT INTO`, `UPDATE`, `SELECT`.
- **Filtering & Sorting:** `WHERE`, `BETWEEN`, `IN`, `ORDER BY`.
- **Joins:** `INNER JOIN`, `LEFT JOIN` (including handling un-enrolled students, courses with zero enrollments, and enrollments without payments).
- **Aggregation:** `COUNT()`, `SUM()`, `GROUP BY`, `HAVING`.
- **Views & Indexes:** `CREATE OR REPLACE VIEW`, `CREATE INDEX`, `EXPLAIN`.
- **Transactions:** `START TRANSACTION`, `COMMIT`, `ROLLBACK`.

## 9. Assessment Tasks & Completion Status

| Part | Task Description | File(s) | Status |
| :--- | :--- | :--- | :--- |
| Part 1 | Project folder structure | All folders & files | Completed (scripts ready) |
| Part 2 | Database creation (`online_course_enrollment`) | `01_create_tables.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 3 | Create four tables with constraints | `01_create_tables.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 4 | Insert sample records (10, 5, 15, 15) | `02_insert_records.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 5 | Basic SQL queries (`WHERE`, `BETWEEN`) | `03_basic_queries.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 6 | Join operations (`INNER JOIN`, `LEFT JOIN`) | `04_joins.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 7 | Aggregate queries (`GROUP BY`, `HAVING`, `SUM`) | `05_aggregate_queries.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 8 | View creation (`student_course_payment_view`) | `06_view_and_index.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 9 | Index creation (`idx_enrollment_student_id`) & `EXPLAIN` | `06_view_and_index.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 10 | Transaction management (`COMMIT`, `ROLLBACK`) | `07_transactions.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 11 | Pending payment query | `08_pending_payments.sql`, `online_course_enrollment.sql` | Completed (scripts ready) |
| Part 12 | Main executable SQL file | `database/online_course_enrollment.sql` | Completed (scripts ready) |
| Part 13 | Documentation (`README.md`, `sample-output.md`, `screenshots/README.md`) | `README.md`, `results/sample-output.md`, `screenshots/README.md` | Completed |

> **Note:** Execution against a live MySQL 8.0 server in MySQL Workbench should be performed manually to capture screenshots and verify outputs.

## 10. How to Execute the Project in MySQL Workbench

### Option A: Run Modular Scripts in Order
1. Open **MySQL Workbench 8.0** and connect to your local MySQL 8.0 instance.
2. Open and execute the files in `queries/` in exact numerical order:
   1. `queries/01_create_tables.sql`
   2. `queries/02_insert_records.sql`
   3. `queries/03_basic_queries.sql`
   4. `queries/04_joins.sql`
   5. `queries/05_aggregate_queries.sql`
   6. `queries/06_view_and_index.sql`
   7. `queries/07_transactions.sql`
   8. `queries/08_pending_payments.sql`

### Option B: Run the Complete Single Script
1. Open `database/online_course_enrollment.sql` in MySQL Workbench.
2. Click the **Execute (Lightning Bolt)** icon to run the entire script from start to finish.
3. Inspect each result tab in the Result Grid.

## 11. Expected Results
- **3** students belong to the `Computer Science` department (`101`, `103`, `106`).
- **5** students (`101`–`105`) are enrolled in multiple courses (**12** enrollment rows).
- **2** students (`109` Arjun Deshmukh, `110` Divya Menon) appear in the `LEFT JOIN` with `NULL` course name.
- **3** courses (`Java Programming` with 5, `Python Programming` with 4, `Database Management System` with 4) have more than 3 enrollments; `Data Analytics` has **0** enrollments.
- Total revenue from initial `Successful` payments is **`128000.00`** (or **`143000.00`** if queried after `07_transactions.sql` commits `payment_id = 403`).
- `08_pending_payments.sql` lists **5** incomplete payments before `07_transactions.sql` (or **4** after `payment_id = 403` is committed).
- Detailed expected output tables are documented in [results/sample-output.md](results/sample-output.md).

## 12. Screenshot Documentation
After executing the queries in MySQL Workbench, capture and save screenshots in the `screenshots/` folder following the 15-item checklist in [screenshots/README.md](screenshots/README.md).

## 13. Conclusion
This project demonstrates end-to-end relational database design and analytics in MySQL 8.0—covering schema normalization, referential integrity, multi-table joins, aggregation reporting, view abstraction, index optimization, and ACID transaction management.
