
# Day 18 – Relational Database Concepts

## 1. Objective

To understand relational database concepts, tables,
relationships, database keys and normalization.

## 2. Relational Database Concepts

### Tables
Tables store data in rows and columns.

### Primary Key
Uniquely identifies every record in a table.

### Candidate Key
A minimal attribute or combination of attributes
that uniquely identifies a record.

### Foreign Key
Connects one table with another table.

## 3. Database Relationships

### One-to-One (1:1)
One record is associated with at most one record
in another table.

Example: Person and Passport.

### One-to-Many (1:N)
One record can be associated with multiple records.

Example: One faculty member teaches multiple courses.

### Many-to-Many (M:N)
Multiple students can register for multiple courses.

A junction table resolves this relationship.

Example: Students, Registrations and Courses.

## 4. Normalisation Workshop

### Original Flat Table: college_registrations

| Registration ID | Student | Course | Faculty | Fee |
|---|---|---|---|---|
| 1 | Arun | Java | Ravi | 5000 |
| 2 | Arun | Python | Priya | 4000 |
| 3 | Meena | Java | Ravi | 5000 |
| 4 | Meena | SQL | Suresh | 3500 |
| 5 | Karthik | Python | Priya | 4000 |

### Problems in the Original Table

1. Data redundancy: Student and faculty information repeats.
2. Update anomaly: Faculty information needs multiple updates.
3. Insertion anomaly: A course cannot conveniently be added without a registration.
4. Deletion anomaly: Deleting the last registration may remove course information.

## 5. First Normal Form (1NF)

Rules:
- Each cell contains one atomic value.
- No repeating groups.
- Every record has a unique identifier.

The registration_id identifies each record.

## 6. Second Normal Form (2NF)

Rules:
- Must satisfy 1NF.
- Remove partial dependencies.

Separate the information into:

### Students

| student_id (PK) | student_name |
|---|---|
| 101 | Arun |
| 102 | Meena |
| 103 | Karthik |

### Courses

| course_id (PK) | course_name | faculty_id | faculty_name | fee |
|---|---|---|---|---|
| 201 | Java | 301 | Ravi | 5000 |
| 202 | Python | 302 | Priya | 4000 |
| 203 | SQL | 303 | Suresh | 3500 |

### Registrations

| registration_id (PK) | student_id (FK) | course_id (FK) |
|---|---|---|
| 1 | 101 | 201 |
| 2 | 101 | 202 |
| 3 | 102 | 201 |
| 4 | 102 | 203 |
| 5 | 103 | 202 |

## 7. Third Normal Form (3NF)

Rules:
- Must satisfy 2NF.
- Remove transitive dependencies.

### Students

| student_id (PK) | student_name |
|---|---|
| 101 | Arun |
| 102 | Meena |
| 103 | Karthik |

### Faculty

| faculty_id (PK) | faculty_name |
|---|---|
| 301 | Ravi |
| 302 | Priya |
| 303 | Suresh |

### Courses

| course_id (PK) | course_name | faculty_id (FK) | fee |
|---|---|---|---|
| 201 | Java | 301 | 5000 |
| 202 | Python | 302 | 4000 |
| 203 | SQL | 303 | 3500 |

### Registrations

| registration_id (PK) | student_id (FK) | course_id (FK) |
|---|---|---|
| 1 | 101 | 201 |
| 2 | 101 | 202 |
| 3 | 102 | 201 |
| 4 | 102 | 203 |
| 5 | 103 | 202 |

## 8. Final 3NF Design and Keys

| Table | Primary Key | Foreign Key |
|---|---|---|
| Students | student_id | None |
| Faculty | faculty_id | None |
| Courses | course_id | faculty_id |
| Registrations | registration_id | student_id, course_id |

Candidate keys:
- Students: student_id
- Faculty: faculty_id
- Courses: course_id
- Registrations: registration_id

Each primary key uniquely identifies a record.
Foreign keys maintain relationships between tables.

## 9. RDBMS vs NoSQL

| Feature | RDBMS | NoSQL |
|---|---|---|
| Structure | Tables | Documents, key-value, etc. |
| Schema | Structured | Flexible |
| Relationships | Foreign keys and joins | Embedded or application-managed |
| Query | SQL | Database-specific |
| Use cases | Banking, college management | Large-scale flexible data |

### When to use RDBMS
- Structured data.
- Related tables.
- Transactions and consistency.

### When to use NoSQL
- Flexible data structures.
- Large-scale distributed data.
- Document-based applications.

## 10. Conclusion

The college_registrations table was normalized from
1NF to 2NF and finally 3NF.

The final design contains Students, Faculty, Courses
and Registrations.

Normalization reduces redundancy, prevents anomalies
and maintains relationships using primary and foreign keys.

