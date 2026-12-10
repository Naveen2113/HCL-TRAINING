# Sample Expected Output – Online Course Enrollment and Analytics Management System

This document provides the expected query results based on the sample dataset in `queries/02_insert_records.sql`.

---

## 1. Basic Queries (`03_basic_queries.sql`)

### 1.1 Display All Students
- **Purpose:** Retrieve all 10 registered students ordered by `student_id`.
- **SQL Query:**
```sql
SELECT student_id, student_name, department, email, admission_date
FROM students
ORDER BY student_id;
```
- **Expected Result (10 rows):**

| student_id | student_name | department | email | admission_date |
| :--- | :--- | :--- | :--- | :--- |
| 101 | Aarav Sharma | Computer Science | aarav.sharma@example.in | 2024-07-15 |
| 102 | Priya Nair | Information Technology | priya.nair@example.in | 2024-07-16 |
| 103 | Rohan Verma | Computer Science | rohan.verma@example.in | 2024-07-18 |
| 104 | Ananya Iyer | Electronics | ananya.iyer@example.in | 2024-07-20 |
| 105 | Vikram Patel | Mechanical | vikram.patel@example.in | 2024-07-22 |
| 106 | Sneha Kulkarni | Computer Science | sneha.kulkarni@example.in | 2024-07-25 |
| 107 | Karthik Reddy | Information Technology | karthik.reddy@example.in | 2024-07-28 |
| 108 | Meera Joshi | Civil | meera.joshi@example.in | 2024-08-01 |
| 109 | Arjun Deshmukh | Electronics | arjun.deshmukh@example.in | 2024-08-03 |
| 110 | Divya Menon | Mechanical | divya.menon@example.in | 2024-08-05 |

### 1.2 Display All Courses
- **Purpose:** Retrieve all 5 courses ordered by `course_id`.
- **SQL Query:**
```sql
SELECT course_id, course_name, category, course_fee
FROM courses
ORDER BY course_id;
```
- **Expected Result (5 rows):**

| course_id | course_name | category | course_fee |
| :--- | :--- | :--- | :--- |
| 201 | Java Programming | Programming | 12000.00 |
| 202 | Python Programming | Programming | 10000.00 |
| 203 | Database Management System | Database | 15000.00 |
| 204 | Web Development | Full Stack | 18000.00 |
| 205 | Data Analytics | Data Science | 20000.00 |

### 1.3 Computer Science Students (`WHERE`)
- **Purpose:** Filter students belonging to the `Computer Science` department.
- **SQL Query:**
```sql
SELECT student_id, student_name, department, email, admission_date
FROM students
WHERE department = 'Computer Science'
ORDER BY student_id;
```
- **Expected Result (3 rows):**

| student_id | student_name | department | email | admission_date |
| :--- | :--- | :--- | :--- | :--- |
| 101 | Aarav Sharma | Computer Science | aarav.sharma@example.in | 2024-07-15 |
| 103 | Rohan Verma | Computer Science | rohan.verma@example.in | 2024-07-18 |
| 106 | Sneha Kulkarni | Computer Science | sneha.kulkarni@example.in | 2024-07-25 |

### 1.4 Courses with Fees Between 5,000 and 20,000 (`BETWEEN`)
- **Purpose:** List courses whose fee falls between 5,000 and 20,000 inclusive, sorted by fee.
- **SQL Query:**
```sql
SELECT course_id, course_name, category, course_fee
FROM courses
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee;
```
- **Expected Result (5 rows):**

| course_id | course_name | category | course_fee |
| :--- | :--- | :--- | :--- |
| 202 | Python Programming | Programming | 10000.00 |
| 201 | Java Programming | Programming | 12000.00 |
| 203 | Database Management System | Database | 15000.00 |
| 204 | Web Development | Full Stack | 18000.00 |
| 205 | Data Analytics | Data Science | 20000.00 |

---

## 2. Join Operations (`04_joins.sql`)

### 2.1 INNER JOIN – Students Enrolled in Multiple Courses
- **Purpose:** Show course enrollments for students registered in more than 1 course (`GROUP BY` + `HAVING COUNT(course_id) > 1`).
- **SQL Query:**
```sql
SELECT
    s.student_id      AS `Student ID`,
    s.student_name    AS `Student Name`,
    c.course_name     AS `Course Name`,
    e.enrollment_date AS `Enrollment Date`
FROM students s
INNER JOIN enrollments e ON s.student_id = e.student_id
INNER JOIN courses c     ON e.course_id = c.course_id
WHERE s.student_id IN (
    SELECT student_id
    FROM enrollments
    GROUP BY student_id
    HAVING COUNT(course_id) > 1
)
ORDER BY s.student_id, e.enrollment_date;
```
- **Expected Result (12 rows across 5 students: 101–105):**

| Student ID | Student Name | Course Name | Enrollment Date |
| :--- | :--- | :--- | :--- |
| 101 | Aarav Sharma | Java Programming | 2024-08-10 |
| 101 | Aarav Sharma | Python Programming | 2024-08-15 |
| 101 | Aarav Sharma | Database Management System | 2024-09-01 |
| 102 | Priya Nair | Java Programming | 2024-08-12 |
| 102 | Priya Nair | Web Development | 2024-09-05 |
| 103 | Rohan Verma | Java Programming | 2024-08-14 |
| 103 | Rohan Verma | Python Programming | 2024-08-20 |
| 103 | Rohan Verma | Database Management System | 2024-09-08 |
| 104 | Ananya Iyer | Python Programming | 2024-08-18 |
| 104 | Ananya Iyer | Database Management System | 2024-09-10 |
| 105 | Vikram Patel | Java Programming | 2024-08-22 |
| 105 | Vikram Patel | Web Development | 2024-09-12 |

### 2.2 LEFT JOIN – All Students Including Un-enrolled Students
- **Purpose:** Display all students and their enrolled courses, including students with zero enrollments (`NULL` course name).
- **SQL Query:**
```sql
SELECT
    s.student_id   AS `Student ID`,
    s.student_name AS `Student Name`,
    c.course_name  AS `Course Name`
FROM students s
LEFT JOIN enrollments e ON s.student_id = e.student_id
LEFT JOIN courses c     ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_name;
```
- **Expected Result (17 rows; students 109 and 110 show `NULL`):**

| Student ID | Student Name | Course Name |
| :--- | :--- | :--- |
| 101 | Aarav Sharma | Database Management System |
| 101 | Aarav Sharma | Java Programming |
| 101 | Aarav Sharma | Python Programming |
| 102 | Priya Nair | Java Programming |
| 102 | Priya Nair | Web Development |
| 103 | Rohan Verma | Database Management System |
| 103 | Rohan Verma | Java Programming |
| 103 | Rohan Verma | Python Programming |
| 104 | Ananya Iyer | Database Management System |
| 104 | Ananya Iyer | Python Programming |
| 105 | Vikram Patel | Java Programming |
| 105 | Vikram Patel | Web Development |
| 106 | Sneha Kulkarni | Java Programming |
| 107 | Karthik Reddy | Python Programming |
| 108 | Meera Joshi | Database Management System |
| 109 | Arjun Deshmukh | NULL |
| 110 | Divya Menon | NULL |

---

## 3. Aggregate Queries (`05_aggregate_queries.sql`)

### 3.1 Course-wise Enrollment Report
- **Purpose:** Count enrollments per course, including courses with zero enrollments (`Data Analytics`).
- **SQL Query:**
```sql
SELECT
    c.course_id            AS `Course ID`,
    c.course_name          AS `Course Name`,
    COUNT(e.enrollment_id) AS `Total Enrollments`
FROM courses c
LEFT JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY `Total Enrollments` DESC, c.course_id;
```
- **Expected Result (5 rows):**

| Course ID | Course Name | Total Enrollments |
| :--- | :--- | :--- |
| 201 | Java Programming | 5 |
| 202 | Python Programming | 4 |
| 203 | Database Management System | 4 |
| 204 | Web Development | 2 |
| 205 | Data Analytics | 0 |

### 3.2 Courses with More Than Three Enrollments (`HAVING`)
- **Purpose:** Filter courses with `COUNT(*) > 3`.
- **SQL Query:**
```sql
SELECT
    c.course_id   AS `Course ID`,
    c.course_name AS `Course Name`,
    COUNT(*)      AS `Total Enrollments`
FROM courses c
INNER JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(*) > 3
ORDER BY `Total Enrollments` DESC, c.course_id;
```
- **Expected Result (3 rows):**

| Course ID | Course Name | Total Enrollments |
| :--- | :--- | :--- |
| 201 | Java Programming | 5 |
| 202 | Python Programming | 4 |
| 203 | Database Management System | 4 |

### 3.3 Total Revenue from Successful Payments (`SUM`)
- **Purpose:** Sum `amount` where `payment_status = 'Successful'`.
- **SQL Query:**
```sql
SELECT SUM(amount) AS total_successful_revenue
FROM payments
WHERE payment_status = 'Successful';
```
- **Expected Result (1 row, before `07_transactions.sql` commits `payment_id = 403`):**

| total_successful_revenue |
| :--- |
| 128000.00 |

*(Note: After `07_transactions.sql` commits `payment_id = 403` (`15000.00`) as `Successful`, this total becomes `143000.00`.)*

---

## 4. View & Index (`06_view_and_index.sql`)

### 4.1 `student_course_payment_view`
- **Purpose:** Provide a unified view of student name, course name, enrollment date, and payment status across all 4 tables.
- **SQL Query:**
```sql
SELECT * FROM student_course_payment_view ORDER BY enrollment_date, student_name;
```
- **Expected Result:** Returns 15 rows (one per enrollment with its payment status).

### 4.2 Index `idx_enrollment_student_id` & `EXPLAIN`
- **Purpose:** Speed up lookups on `enrollments(student_id)` and verify index usage with `EXPLAIN`.
- **Expected Result:** `EXPLAIN` shows `idx_enrollment_student_id` (or `uq_student_course`) in `possible_keys` and `key` with `ref` access type for `student_id = 101`, returning 3 rows (`301`, `302`, `303`).

---

## 5. Transaction Management (`07_transactions.sql`)

### 5.1 COMMIT Example
- **Purpose:** Update `payment_id = 403` from `Pending` (`NULL` date) to `Successful` (`2024-09-20`) and persist it with `COMMIT`.
- **Expected Result:** Both the in-transaction `SELECT` and post-`COMMIT` `SELECT` show:

| payment_id | enrollment_id | amount | payment_date | payment_status |
| :--- | :--- | :--- | :--- | :--- |
| 403 | 303 | 15000.00 | 2024-09-20 | Successful |

### 5.2 ROLLBACK Example
- **Purpose:** Temporarily update `payment_id = 410` amount to `12500.00`, inspect it, then `ROLLBACK`.
- **Expected Result:**
  - Inside transaction: `amount` is `12500.00`.
  - After `ROLLBACK`: `amount` is restored to `15000.00`.

---

## 6. Pending Payment Query (`08_pending_payments.sql`)

- **Purpose:** Identify enrolled students whose payment is `Pending`, `Failed`, or missing (`LEFT JOIN`).
- **SQL Query:**
```sql
SELECT
    s.student_id                              AS `Student ID`,
    s.student_name                            AS `Student Name`,
    c.course_name                             AS `Course Name`,
    e.enrollment_id                           AS `Enrollment ID`,
    COALESCE(p.payment_status, 'No Payment')  AS `Payment Status`
FROM enrollments e
INNER JOIN students s ON e.student_id = s.student_id
INNER JOIN courses c  ON e.course_id = c.course_id
LEFT JOIN payments p  ON e.enrollment_id = p.enrollment_id
WHERE p.payment_status IN ('Pending', 'Failed')
   OR p.payment_id IS NULL
ORDER BY s.student_id, e.enrollment_id;
```
- **Expected Result (when run after `07_transactions.sql`, 4 rows; before `07_transactions.sql`, includes `303` as `Pending`):**

| Student ID | Student Name | Course Name | Enrollment ID | Payment Status |
| :--- | :--- | :--- | :--- | :--- |
| 103 | Rohan Verma | Python Programming | 307 | Failed |
| 104 | Ananya Iyer | Database Management System | 310 | Pending |
| 105 | Vikram Patel | Web Development | 312 | Failed |
| 107 | Karthik Reddy | Python Programming | 314 | Pending |
