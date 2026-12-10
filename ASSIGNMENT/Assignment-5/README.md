# Assignment 5 — SQL and Database (`student_course_db`)

## Project Overview
This project demonstrates relational database design and SQL querying using **MySQL 8.0** and **MySQL Workbench**. It models a student course enrollment system (`student_course_db`) with normalized tables, foreign key constraints, filtering queries, table joins, aggregate reporting, and ACID transaction control (`COMMIT` and `ROLLBACK`).

## Objectives
- Design a relational database (`student_course_db`) with three related tables: `students`, `courses`, and `enrollments`.
- Enforce data integrity using `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, and `NOT NULL` constraints.
- Populate the tables with realistic sample records.
- Practice filtering data using `WHERE`, `IN`, `BETWEEN`, and `LIKE`.
- Combine data across tables using `INNER JOIN` and `LEFT JOIN`.
- Generate summary reports using `COUNT()`, `AVG()`, `GROUP BY`, and `HAVING`.
- Demonstrate `START TRANSACTION`, `COMMIT`, and `ROLLBACK` safely in an isolated test database (`transaction_demo_db`) without altering the assignment data.

## Technologies Used
- **Database Engine:** MySQL 8.0 (InnoDB storage engine)
- **Client Tool:** MySQL Workbench 8.0
- **Language:** SQL

## Database Schema Explanation

### 1. `students`
Stores student profile details.
| Column | Data Type | Constraints |
| :--- | :--- | :--- |
| `student_id` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `first_name` | `VARCHAR(50)` | `NOT NULL` |
| `last_name` | `VARCHAR(50)` | `NOT NULL` |
| `email` | `VARCHAR(100)` | `NOT NULL`, `UNIQUE` |
| `age` | `INT` | `NOT NULL` |
| `gender` | `VARCHAR(15)` | `NOT NULL` |
| `city` | `VARCHAR(50)` | `NOT NULL` |

### 2. `courses`
Stores available courses, durations, and fees.
| Column | Data Type | Constraints |
| :--- | :--- | :--- |
| `course_id` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `course_name` | `VARCHAR(100)` | `NOT NULL` |
| `course_duration` | `VARCHAR(50)` | `NOT NULL` |
| `course_fee` | `DECIMAL(10, 2)` | `NOT NULL` |

### 3. `enrollments`
Junction table recording which student enrolled in which course, the enrollment date, and marks obtained.
| Column | Data Type | Constraints |
| :--- | :--- | :--- |
| `enrollment_id` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `student_id` | `INT` | `NOT NULL`, `FOREIGN KEY` → `students(student_id)` |
| `course_id` | `INT` | `NOT NULL`, `FOREIGN KEY` → `courses(course_id)` |
| `enrollment_date` | `DATE` | `NOT NULL` |
| `marks` | `INT` | Nullable |

## Table Relationships
- **One-to-Many (`students` → `enrollments`):** One student can have multiple course enrollments.
- **One-to-Many (`courses` → `enrollments`):** One course can have multiple student enrollments.
- **Many-to-Many (`students` ↔ `courses`):** Implemented via the `enrollments` junction table.

## Schema Diagram
- Visual ER Diagram: ![ER Diagram](schema/schema-diagram.png)
- Mermaid Source: [schema/schema-diagram.mmd](schema/schema-diagram.mmd)

## Database Normalization (1NF, 2NF, 3NF)
The `student_course_db` schema is normalized up to **Third Normal Form (3NF)**:
- **1NF:** All columns store atomic values, with no repeating groups and a unique `PRIMARY KEY` on every table.
- **2NF:** All non-key columns depend fully on their table's primary key (`student_id`, `course_id`, or `enrollment_id`), with no partial dependencies.
- **3NF:** No transitive dependencies exist; student details stay in `students`, course details stay in `courses`, and `enrollments` links them via foreign keys.

For the full explanation, see [documentation/normalization-explanation.md](documentation/normalization-explanation.md).

## SQL Concepts Covered
- **DDL (Data Definition Language):** `CREATE DATABASE`, `CREATE TABLE`, `DROP TABLE`, `AUTO_INCREMENT`, `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `NOT NULL`.
- **DML (Data Manipulation Language):** `INSERT INTO`, `UPDATE`.
- **DQL (Data Query Language):** `SELECT`, `WHERE`, `IN`, `BETWEEN`, `LIKE`, `ORDER BY`.
- **Joins:** `INNER JOIN`, `LEFT JOIN`.
- **Aggregation & Grouping:** `COUNT()`, `AVG()`, `ROUND()`, `GROUP BY`, `HAVING`.
- **TCL (Transaction Control Language):** `START TRANSACTION`, `COMMIT`, `ROLLBACK`.

## How to Execute in MySQL Workbench
1. Open **MySQL Workbench** and connect to your local MySQL 8.0 server.
2. Open and execute the scripts **in order** using `File` → `Open SQL Script...` (or `Ctrl + Shift + O`) and clicking the **Execute** (lightning bolt) icon:
   1. `database/01_create_database.sql` — Creates and selects `student_course_db`.
   2. `database/02_create_tables.sql` — Creates `students`, `courses`, and `enrollments`.
   3. `database/03_insert_records.sql` — Inserts 12 students, 5 courses, and 16 enrollments.
   4. `queries/04_where_in_between_like.sql` — Runs filtering queries.
   5. `queries/05_inner_left_joins.sql` — Runs `INNER JOIN` and `LEFT JOIN` queries.
   6. `queries/06_group_by_having_aggregates.sql` — Generates the course-wise aggregate report.
   7. `queries/07_transactions.sql` — Runs `COMMIT` and `ROLLBACK` demos on `transaction_demo_db`.

## Query Explanations & Expected Outputs
Detailed expected results for every query are documented in [query-outputs/query-results-guide.md](query-outputs/query-results-guide.md).

- **`03_insert_records.sql` (Row Count Check):**
  - `students`: 12 rows (10 enrolled, 2 unenrolled for `LEFT JOIN` testing)
  - `courses`: 5 rows
  - `enrollments`: 16 rows
- **`04_where_in_between_like.sql`:**
  - `WHERE city = 'Bengaluru'` returns Aarav Sharma and Karthik Rao.
  - `IN ('Bengaluru', 'Hyderabad', 'Pune')` returns 6 students across those three cities.
  - `BETWEEN 80 AND 90` returns enrollments with marks in the 80–90 range.
  - `LIKE 'A%'` returns Aarav, Ananya, and Arjun; `LIKE '%@gmail.com'` returns all Gmail users.
- **`05_inner_left_joins.sql`:**
  - `INNER JOIN` returns 16 rows (only students who have matching records in `enrollments`).
  - `LEFT JOIN` returns 18 rows (the 16 enrolled rows plus **Siddharth Joshi** and **Neha Kapoor** with `NULL` values for `course_name`, `enrollment_date`, and `marks`).
- **`06_group_by_having_aggregates.sql`:**
  - Displays courses with at least 2 enrolled students (`SQL and Relational Databases`, `Web Development with React`, `Python for Data Science`, and `Java Full Stack Development`) along with their student count and rounded average marks. `Cloud Computing Fundamentals` (1 student) is excluded by `HAVING COUNT(e.student_id) >= 2`.

## Transaction Behavior
In `queries/07_transactions.sql`, a separate `transaction_demo_db` database and `InnoDB` table (`student_wallet`) are used so the main `student_course_db` data remains untouched:
1. **`COMMIT` Demo:** `START TRANSACTION` begins a transaction, deducts `2000.00` from Aarav Sharma, and inserts Kiran Verma (`5000.00`). Calling `COMMIT` permanently writes both changes to the database.
2. **`ROLLBACK` Demo:** `START TRANSACTION` begins a second transaction, deducts `3000.00` from Ananya Reddy, and inserts a temporary row (`Temp Student`). Calling `ROLLBACK` undoes all uncommitted changes, restoring Ananya's balance to `15000.00` and removing `Temp Student`.

For a full comparison of `START TRANSACTION`, `COMMIT`, and `ROLLBACK`, see [documentation/transaction-explanation.md](documentation/transaction-explanation.md).

## Screenshots

> Add your MySQL Workbench screenshots to the `screenshots/` folder using the filenames below.

1. **Database & Tables Creation**
   ![Database and Tables](screenshots/01_database_and_tables.png)
2. **Sample Records Inserted**
   ![Insert Records](screenshots/02_insert_records.png)
3. **SELECT Filtering (`WHERE`, `IN`, `BETWEEN`, `LIKE`)**
   ![SELECT Filters](screenshots/03_select_filters.png)
4. **Joins (`INNER JOIN` & `LEFT JOIN`)**
   ![INNER and LEFT JOIN](screenshots/04_inner_and_left_joins.png)
5. **Aggregate Report (`GROUP BY` & `HAVING`)**
   ![GROUP BY and HAVING Report](screenshots/05_group_by_having_report.png)
6. **Transactions (`COMMIT` & `ROLLBACK`)**
   ![Transactions COMMIT and ROLLBACK](screenshots/06_transactions_commit_rollback.png)

## Submission Checklist
- [x] Database and table creation scripts (`database/01_create_database.sql`, `database/02_create_tables.sql`)
- [x] Sample data script (`database/03_insert_records.sql`)
- [x] Filtering, Joins, Aggregates, and Transaction SQL scripts (`queries/04_*.sql` – `07_*.sql`)
- [x] ER diagram files (`schema/schema-diagram.mmd`, `schema/schema-diagram.png`)
- [x] Normalization and transaction documentation (`documentation/`)
- [x] Query results guide (`query-outputs/query-results-guide.md`)
- [ ] Capture all 6 MySQL Workbench screenshots in `screenshots/`
- [ ] Push completed repository to GitHub
