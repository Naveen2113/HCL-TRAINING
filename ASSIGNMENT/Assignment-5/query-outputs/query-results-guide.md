# Query Results Guide

This guide explains the **expected output and behavior** of every SQL script in `queries/` when executed in MySQL 8.0 after running `database/01_create_database.sql`, `database/02_create_tables.sql`, and `database/03_insert_records.sql`.

> **Note:** Run the scripts yourself in MySQL Workbench and compare your Result Grid against the expectations below.

---

## 1. `queries/04_where_in_between_like.sql`

### Query 1 — `SELECT` with `WHERE`
- **Filter:** `WHERE city = 'Bengaluru'`
- **Expected Result:** Returns **2 rows** (`Aarav Sharma` and `Karthik Rao`), because they are the only students with `city = 'Bengaluru'`.

### Query 2 — `SELECT` with `IN`
- **Filter:** `WHERE city IN ('Bengaluru', 'Hyderabad', 'Pune')`
- **Expected Result:** Returns **6 rows** ordered by `city`, then `first_name`:
  - Bengaluru: `Aarav Sharma`, `Karthik Rao`
  - Hyderabad: `Ananya Reddy`, `Divya Menon`
  - Pune: `Rohan Patel`, `Sneha Kulkarni`

### Query 3 — `SELECT` with `BETWEEN`
- **Filter:** `WHERE marks BETWEEN 80 AND 90`
- **Expected Result:** Returns enrollments whose `marks` are between `80` and `90` inclusive (`90`, `89`, `88`, `87`, `85`, `84`, `82`, `81`), ordered from highest to lowest marks.

### Query 4A & 4B — `SELECT` with `LIKE`
- **Query 4A (`first_name LIKE 'A%'`):** Returns **3 rows** (`Aarav Sharma`, `Ananya Reddy`, `Arjun Mehta`).
- **Query 4B (`email LIKE '%@gmail.com'`):** Returns **8 rows** (all students whose email ends with `@gmail.com`, excluding `@yahoo.com` and `@outlook.com` addresses).

---

## 2. `queries/05_inner_left_joins.sql`

### Query 1 — `INNER JOIN`
- **Tables Joined:** `students` → `enrollments` → `courses`
- **Expected Result:** Returns **16 rows** (one for each valid enrollment). Students `11` (`Siddharth Joshi`) and `12` (`Neha Kapoor`) do **not** appear because they have no matching rows in `enrollments`.

### Query 2 — `LEFT JOIN`
- **Tables Joined:** `students` `LEFT JOIN` `enrollments` `LEFT JOIN` `courses`
- **Expected Result:** Returns **18 rows**:
  - The **16** enrolled student-course rows.
  - Plus **2 extra rows** for `Siddharth Joshi` and `Neha Kapoor` with `NULL` in `course_name`, `enrollment_date`, and `marks`.

---

## 3. `queries/06_group_by_having_aggregates.sql`

### Query 1 — Course-Wise Report (`HAVING COUNT(e.student_id) >= 2`)
- **Aggregates Used:** `COUNT(e.student_id)` and `ROUND(AVG(e.marks), 2)`
- **Expected Result:** Returns **4 rows** ordered by `average_marks DESC`:
  - `SQL and Relational Databases`: `4` students, average `90.00`
  - `Web Development with React`: `3` students, average `87.67`
  - `Python for Data Science`: `4` students, average `84.00`
  - `Java Full Stack Development`: `4` students, average `75.50`
- **Why `Cloud Computing Fundamentals` is excluded:** It has only `1` enrolled student, so `HAVING COUNT(e.student_id) >= 2` filters it out.

### Query 2 — Reference Query (Without `HAVING`)
- **Expected Result:** Returns all **5 courses**, including `Cloud Computing Fundamentals` with `total_enrolled_students = 1` and `average_marks = 93.00`.

---

## 4. `queries/07_transactions.sql`

- **Initial `SELECT * FROM student_wallet;`:** Shows 2 rows (`Aarav Sharma` = `10000.00`, `Ananya Reddy` = `15000.00`).
- **After Demo 1 (`COMMIT`):** Shows 3 rows (`Aarav Sharma` = `8000.00`, `Ananya Reddy` = `15000.00`, `Kiran Verma` = `5000.00`).
- **Inside Demo 2 (Before `ROLLBACK`):** Temporarily shows `Ananya Reddy` = `12000.00` and `Temp Student` = `1000.00`.
- **After Demo 2 (`ROLLBACK`):** Reverts back to the post-Demo 1 state (`Ananya Reddy` = `15000.00` and `Temp Student` removed).
