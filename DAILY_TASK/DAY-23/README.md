# Day 23 – AI Integration (Modern Java + SQL)

## Objective

To explore AI-assisted code generation using Java Streams and SQL queries, and validate generated outputs using known sample datasets.

## Technologies Used

- Java
- Java Stream API
- MySQL
- MySQL Workbench
- Git and GitHub
- AI coding assistance

## 1. Java Stream Operations

Implemented three Java Stream pipelines.

### Pipeline 1: Salary Filtering

Filtered employees earning more than ₹50,000 using `filter()`.

### Pipeline 2: Department-wise Average Salary

Calculated average salary for each department using `groupingBy()` and `averagingDouble()`.

### Pipeline 3: Top 3 Highest-Paid Employees

Sorted employees by salary in descending order and selected the top three using `sorted()` and `limit()`.

## 2. SQL Database

Created a MySQL database named `day23_ai_integration`.

### Tables

**Employees**
- Employee ID
- Employee Name
- Department
- Salary
- Experience
- Department ID

**Departments**
- Department ID
- Department Name
- Location

The database contains eight employee records and four department records.

## 3. SQL Reports

Implemented four SQL reports:

1. Employees earning above ₹50,000 using `WHERE`.
2. Department-wise employee count and average salary using `GROUP BY`, `COUNT()` and `AVG()`.
3. Departments with average salary above ₹50,000 using `HAVING`.
4. Department-wise employee count using `LEFT JOIN`.

## 4. AI Code Validation

Validated AI-assisted Java and SQL code against known sample datasets.

### Java Corrections

- Corrected sorting direction using `reversed()`.
- Validated department-wise average salary calculations using the correct grouping and collector.

### SQL Corrections

- Corrected missing GROUP BY column issues.
- Replaced incorrect aggregate filtering in `WHERE` with `HAVING`.
- Replaced `INNER JOIN` with `LEFT JOIN` to include departments without employees.

## 5. Project Structure

```text
DAY-23/
│
├── JavaStreams/
│   ├── StreamAnalysis.java
│   └── StreamAnalysis.class
│
├── SQL/
│   └── day23_queries.sql
│
├── screenshots/
│   ├── 01-employee-dataset.png
│   ├── 02-salary-report.png
│   ├── 03-department-report.png
│   ├── 04-having-report.png
│   └── 05-left-join-report.png
│
├── AI-USAGE.md
└── README.md
```

## 6. Screenshots

Execution screenshots are available in the `screenshots` folder.

They provide evidence of the employee dataset and SQL report results.

## 7. Learning Outcomes

- Understanding Java Stream pipelines.
- Using filter, grouping, sorting and collectors.
- Generating SQL reports with aggregate functions.
- Understanding GROUP BY and HAVING.
- Understanding INNER JOIN and LEFT JOIN.
- Identifying and correcting AI-generated code errors.
- Validating program outputs against known results.

## Conclusion

Completed Day 23 practical exercises on AI integration with Modern Java and SQL.

The exercise focused on generating code with AI assistance, validating its correctness, identifying common mistakes and documenting the corrected solutions.