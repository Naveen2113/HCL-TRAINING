# Day 19 - CRUD Operations in MySQL

## Overview

This project demonstrates CRUD operations using MySQL. It covers database creation, inserting records, retrieving data, updating records, deleting records, filtering and sorting employee information.

The project uses an Employees and Departments database to practise SQL queries.

## Objectives

- Understand DDL and DML commands.
- Create databases and tables using MySQL.
- Work with different SQL data types.
- Insert multiple records into tables.
- Perform SELECT, UPDATE and DELETE operations.
- Filter records using WHERE, IN, BETWEEN, LIKE and IS NULL.
- Sort records using ORDER BY and LIMIT.
- Practise safe updates and deletions using transactions.

## Technologies Used

- MySQL
- SQL
- MySQL Workbench

## Project Structure

```text
day19-crud-operations/
│
├── schema.sql
├── seed.sql
├── queries.sql
└── README.md
```

## Database Structure

**Database Name:** `day19_crud`

### 1. Departments Table

Stores department information.

| Column | Data Type |
|---|---|
| department_id | INT |
| department_name | VARCHAR(100) |
| location | VARCHAR(100) |
| budget | DECIMAL(12,2) |
| is_active | BOOLEAN |
| created_at | DATETIME |

### 2. Employees Table

Stores employee information.

| Column | Data Type |
|---|---|
| employee_id | INT |
| first_name | VARCHAR(50) |
| last_name | VARCHAR(50) |
| email | VARCHAR(100) |
| salary | DECIMAL(10,2) |
| hire_date | DATE |
| is_active | BOOLEAN |
| department_id | INT |
| phone | VARCHAR(15) |
| created_at | DATETIME |

The `department_id` column connects employees with departments using a foreign key.

## SQL Concepts Covered

### DDL Commands
- CREATE DATABASE
- CREATE TABLE
- DROP DATABASE

### DML Commands
- INSERT
- UPDATE
- DELETE

### Data Retrieval
- SELECT
- WHERE
- IN
- BETWEEN
- LIKE
- IS NULL

### Sorting and Limiting
- ORDER BY
- LIMIT

### Transaction Management
- START TRANSACTION
- ROLLBACK
- COMMIT

## Sample Practice Tasks

1. Find employees earning above 50000.
2. Find employees with salaries between 40000 and 70000.
3. Find employees whose names start with A.
4. Find employees whose names end with a.
5. Find employees in selected departments.
6. Find employees without phone numbers.
7. Find employees hired after January 1, 2022.
8. Display active employees.
9. Sort employees by salary.
10. Find the five highest-paid employees.
11. Filter employees using salary range and department.
12. Sort employees alphabetically by first name.

## How to Execute

Execute the SQL files in the following order:

**Step 1:** Open MySQL Workbench and connect to the MySQL server.

**Step 2:** Execute `schema.sql` to create the database and tables.

**Step 3:** Execute `seed.sql` to insert sample records.

**Step 4:** Execute `queries.sql` to practise CRUD operations and filtering queries.

## Expected Results

| Item | Expected Count |
|---|---:|
| Departments | 20 |
| Employees | 30 |
| Filtering and sorting questions | 12 |

## Learning Outcome

Completed practical exercises on MySQL database creation, CRUD operations, filtering, sorting and transaction handling. Also gained experience in executing SQL scripts and verifying database records.