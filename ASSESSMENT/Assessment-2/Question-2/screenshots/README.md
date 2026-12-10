# Screenshots Checklist – MySQL Workbench Execution

Execute the SQL scripts in **MySQL Workbench 8.0** and save screenshots for each item below in this `screenshots/` directory.

| # | Screenshot Title | Source Script | What to Capture | Captured? |
| :-: | :--- | :--- | :--- | :-: |
| 1 | Database and Table Creation | `01_create_tables.sql` | Action Output showing `CREATE DATABASE` and all 4 `CREATE TABLE` statements succeeded, plus Schema navigator | [ ] |
| 2 | Student Records | `03_basic_queries.sql` (Q1) | Result Grid showing all 10 student rows | [ ] |
| 3 | Course Records | `03_basic_queries.sql` (Q2) | Result Grid showing all 5 course rows | [ ] |
| 4 | Enrollment and Payment Records | `02_insert_records.sql` | `SELECT * FROM enrollments;` and `SELECT * FROM payments;` showing 15 rows each | [ ] |
| 5 | WHERE and BETWEEN Queries | `03_basic_queries.sql` (Q3, Q4) | Result Grids for Computer Science students (3 rows) and courses between 5,000 and 20,000 (5 rows) | [ ] |
| 6 | INNER JOIN Results | `04_joins.sql` (Task 1) | Result Grid showing students enrolled in multiple courses (12 rows across 5 students) | [ ] |
| 7 | LEFT JOIN Results | `04_joins.sql` (Task 2) | Result Grid showing all 10 students, including `Arjun Deshmukh` and `Divya Menon` with `NULL` | [ ] |
| 8 | GROUP BY and COUNT Results | `05_aggregate_queries.sql` (Task 1) | Course-wise enrollment report showing all 5 courses including `Data Analytics` with `0` | [ ] |
| 9 | HAVING Results | `05_aggregate_queries.sql` (Task 2) | Courses with `> 3` enrollments (`Java Programming`, `Python Programming`, `Database Management System`) | [ ] |
| 10 | SUM Revenue Results | `05_aggregate_queries.sql` (Task 3) | Result Grid showing `total_successful_revenue` (`128000.00` before commit / `143000.00` after commit) | [ ] |
| 11 | VIEW Results | `06_view_and_index.sql` | `CREATE OR REPLACE VIEW` output and `SELECT * FROM student_course_payment_view` (15 rows) | [ ] |
| 12 | INDEX and EXPLAIN Results | `06_view_and_index.sql` | `CREATE INDEX` success and `EXPLAIN` output showing `idx_enrollment_student_id` in `possible_keys`/`key` | [ ] |
| 13 | COMMIT Demonstration | `07_transactions.sql` (Ex 1) | Result Grid for `payment_id = 403` showing `Successful` after `COMMIT` | [ ] |
| 14 | ROLLBACK Demonstration | `07_transactions.sql` (Ex 2) | Temporary `12500.00` inside transaction and restored `15000.00` after `ROLLBACK` | [ ] |
| 15 | Pending Payment Query | `08_pending_payments.sql` | Result Grid showing students with `Pending` or `Failed` payments | [ ] |
