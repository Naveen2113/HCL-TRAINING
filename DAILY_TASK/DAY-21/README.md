# Day 21 – Views, Indexing and Constraints

## Overview
This task focuses on implementing database constraints, creating indexes, understanding query execution plans, and creating views using MySQL.

## Database Details
- Database Name: `day21_crud`
- Tables: `departments`, `employees`
- Tool Used: MySQL Workbench

## 1. Database Constraints

Implemented the following constraints:

- **PRIMARY KEY:** Uniquely identifies each record.
- **FOREIGN KEY:** Establishes the relationship between employees and departments.
- **NOT NULL:** Prevents NULL values in required columns.
- **UNIQUE:** Prevents duplicate department names and employee emails.
- **CHECK:** Ensures department budget is non-negative and employee salary is greater than zero.
- **DEFAULT:** Automatically assigns default values when values are not provided.

## 2. Constraint Testing

Tested the constraints using invalid INSERT statements.

| Test | Constraint | Expected Result |
|---|---|---|
| 1 | CHECK – Department budget | Negative budget rejected |
| 2 | CHECK – Employee salary | Zero salary rejected |
| 3 | NOT NULL | NULL first name rejected |
| 4 | UNIQUE – Employee email | Duplicate email rejected |
| 5 | UNIQUE – Department name | Duplicate department name rejected |
| 6 | FOREIGN KEY | Invalid department ID rejected |

All six tests produced the expected constraint errors.

## 3. Indexing

Created the following indexes:

- `idx_employee_department_status` on `department_id` and `is_active`.
- `idx_employee_hire_date` on `hire_date`.

Used `EXPLAIN` to inspect the query execution plan before and after indexing.

## 4. Views

Created the view:

`vw_department_employee_report`

The view displays:
- Department details
- Total employees
- Average salary
- Total salary

## 5. ON DELETE CASCADE

Tested cascading deletion by creating a temporary department and employee.

After deleting the department, the associated employee record was automatically deleted because of the foreign key's `ON DELETE CASCADE` rule.

## 6. Screenshots

The `screenshots` folder contains evidence of the SQL operations, constraint tests, indexing, and view creation.

## Learning Outcomes

- Understanding database constraints.
- Applying primary and foreign keys.
- Creating and verifying indexes.
- Using EXPLAIN to inspect query execution plans.
- Creating views for reporting.
- Understanding cascading deletion.

## Status

Day 21 SQL tasks completed.
