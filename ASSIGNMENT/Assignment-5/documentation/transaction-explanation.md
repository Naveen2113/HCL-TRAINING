# Transaction Control Explanation (`START TRANSACTION`, `COMMIT`, `ROLLBACK`)

## What is a Transaction?
A **database transaction** is a single logical unit of work made up of one or more SQL statements (such as `INSERT`, `UPDATE`, or `DELETE`). In MySQL 8.0, the **InnoDB** storage engine supports **ACID** transactions (Atomicity, Consistency, Isolation, Durability), meaning either **all** statements in a transaction succeed together or **none** of them take effect.

In this project, transactions are demonstrated in [queries/07_transactions.sql](../queries/07_transactions.sql) using an isolated database (`transaction_demo_db`) and an `InnoDB` table (`student_wallet`) so that the main `student_course_db` data is never modified or damaged.

---

## Key Transaction Commands

### 1. `START TRANSACTION`
- Begins a new transaction block and temporarily disables MySQL's default `autocommit` behavior for the current session.
- Any `INSERT`, `UPDATE`, or `DELETE` executed after `START TRANSACTION` is held in a pending (uncommitted) state until you explicitly run `COMMIT` or `ROLLBACK`.

### 2. `COMMIT`
- Permanently saves all changes made since `START TRANSACTION` to the database.
- Once `COMMIT` runs, the changes become visible to all other database sessions and cannot be undone with `ROLLBACK`.
- **In `07_transactions.sql` (Demo 1):**
  - Deducts `2000.00` from `Aarav Sharma` (`account_id = 1`) and inserts `Kiran Verma` (`5000.00`).
  - `COMMIT;` makes both changes permanent (`Aarav Sharma` stays at `8000.00` and `Kiran Verma` remains in `student_wallet`).

### 3. `ROLLBACK`
- Cancels and undoes all uncommitted changes made since `START TRANSACTION`.
- Restores the table to the exact state it had before the transaction started.
- **In `07_transactions.sql` (Demo 2):**
  - Deducts `3000.00` from `Ananya Reddy` (`account_id = 2`) and inserts `Temp Student` (`1000.00`).
  - `ROLLBACK;` discards both changes, restoring `Ananya Reddy` back to `15000.00` and removing `Temp Student`.

---

## Difference Between `COMMIT` and `ROLLBACK`

| Feature | `COMMIT` | `ROLLBACK` |
| :--- | :--- | :--- |
| **Purpose** | Permanently saves transaction changes | Cancels/undoes uncommitted changes |
| **When Used** | When all operations in the transaction succeed | When an error occurs or changes should be aborted |
| **Effect on Data** | Writes changes permanently to disk | Restores data to the pre-transaction state |
| **Reversibility** | Cannot be undone by `ROLLBACK` | Discards the pending transaction completely |
| **Storage Engine Requirement** | Requires transactional engine (e.g., `InnoDB`) | Requires transactional engine (e.g., `InnoDB`) |
