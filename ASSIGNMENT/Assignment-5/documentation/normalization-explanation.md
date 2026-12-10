# Database Normalization Explanation (`student_course_db`)

## What is Normalization?
Database normalization is the process of organizing tables and columns in a relational database to reduce **data redundancy** (duplicate data) and prevent **update, insertion, and deletion anomalies**.

Our `student_course_db` schema consists of three tables: `students`, `courses`, and `enrollments`. Below is how this design satisfies **1NF**, **2NF**, and **3NF**.

---

## 1. First Normal Form (1NF)
**Rule:**
- Every column must hold **atomic** (single, indivisible) values.
- There should be **no repeating groups** or multi-valued attributes (like storing comma-separated courses in one cell).
- Each row must be uniquely identifiable (via a Primary Key).

**How `student_course_db` satisfies 1NF:**
- **`students`:** Each attribute (`student_id`, `first_name`, `last_name`, `email`, `age`, `gender`, `city`) stores a single atomic value. `student_id` is the `PRIMARY KEY`.
- **`courses`:** `course_id`, `course_name`, `course_duration`, and `course_fee` each store one value per cell. `course_id` is the `PRIMARY KEY`.
- **`enrollments`:** Instead of storing a list of course IDs inside `students`, each enrollment is stored as a separate row with its own `enrollment_id` `PRIMARY KEY`, `student_id`, `course_id`, `enrollment_date`, and `marks`.

---

## 2. Second Normal Form (2NF)
**Rule:**
- The table must already be in **1NF**.
- Every non-key column must be **fully functionally dependent** on the entire Primary Key (no **partial dependency** on only part of a composite key).

**How `student_course_db` satisfies 2NF:**
- **`students`:** Has a single-column primary key (`student_id`). All non-key columns (`first_name`, `last_name`, `email`, `age`, `gender`, `city`) depend entirely on `student_id`.
- **`courses`:** Has a single-column primary key (`course_id`). All non-key columns (`course_name`, `course_duration`, `course_fee`) depend entirely on `course_id`.
- **`enrollments`:** Uses a single-column surrogate primary key (`enrollment_id`), and its attributes (`student_id`, `course_id`, `enrollment_date`, `marks`) belong specifically to that enrollment event. Student details (like `first_name`, `city`) are **not** stored here, and course details (like `course_name`, `course_fee`) are **not** stored here—preventing partial dependencies.

---

## 3. Third Normal Form (3NF)
**Rule:**
- The table must already be in **2NF**.
- There must be **no transitive dependency** (a non-key column should not depend on another non-key column; every non-key column must depend *only* on the Primary Key).

**How `student_course_db` satisfies 3NF:**
- **`students`:** `first_name`, `last_name`, `email`, `age`, `gender`, and `city` all describe the student directly identified by `student_id`. None of these columns determine another non-key column.
- **`courses`:** `course_name`, `course_duration`, and `course_fee` all depend directly on `course_id`.
- **`enrollments`:** `enrollment_date` and `marks` depend directly on the enrollment (`enrollment_id`), while `student_id` and `course_id` are `FOREIGN KEY` references rather than duplicated descriptive attributes.

---

## Summary
By separating entities into **`students`**, **`courses`**, and **`enrollments`**:
- Updating a student's `city` or `email` only requires changing **one row** in `students`.
- Updating a `course_fee` only requires changing **one row** in `courses`.
- Adding a new course does not require a student to be enrolled first (no insertion anomaly).
- Deleting an enrollment does not delete the student or the course (no deletion anomaly).
