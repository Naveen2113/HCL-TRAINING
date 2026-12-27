# Day 32 — Spring Data JPA Part 1 (MySQL, Queries, and Flyway)

This task transitions the Books API from Hibernate `create-drop` to **Flyway-managed migrations**, **MySQL connectivity**, **`ddl-auto=validate`**, and **Spring Data JPA** query methods (derived, JPQL, and native SQL).

> **Shared Code Note:** The live consolidated Spring Boot project is in [`../day-35-project-build-day`](../day-35-project-build-day). This folder preserves the Day 32 entity, repository, migration script, and MySQL configuration artifacts.

## Environment Limitation (Honest Status)

- Local `mysql` CLI / MySQL server on port `3306` and `docker` are **not installed** in this environment.
- Therefore:
  - Production/MySQL profile ([`config/application-mysql.properties`](./config/application-mysql.properties)) uses `com.mysql.cj.jdbc.Driver`, `MySQLDialect`, `ddl-auto=validate`, and environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) — **zero hardcoded secrets**.
  - Default `dev` and automated test profiles run H2 in MySQL compatibility mode (`jdbc:h2:mem:booksdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE;...`) with **Flyway enabled** and **`ddl-auto=validate`**, verifying that the SQL migrations execute cleanly and match JPA entity mappings.

## What Was Implemented

1. **Dependencies added** (in `../day-35-project-build-day/pom.xml`):
   - `com.mysql:mysql-connector-j` (managed `9.5.0`)
   - `org.flywaydb:flyway-core` (managed `11.7.2`)
   - `org.flywaydb:flyway-mysql` (managed `11.7.2`)
2. **Entity** ([`entity/Book.java`](./entity/Book.java)):
   - Mapped with `@Entity`, `@Table(name = "books")`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column`, `@PrePersist`, `@PreUpdate`.
3. **Repository** ([`repository/BookRepository.java`](./repository/BookRepository.java)):
   - Derived queries: `findByTitle`, `findByAuthorNameContainingIgnoreCase` (evolved to `findByAuthor_NameContainingIgnoreCase` + `findByAuthorContainingIgnoreCase` after Day 33 normalization), `findByIsbn`.
   - Custom JPQL query: `findByGenreSinceYear`.
   - Custom native SQL query: `findRecentBooksNative`.
4. **Flyway Migration** ([`migration/V1__create_books_table.sql`](./migration/V1__create_books_table.sql)):
   - Creates `books` table with `BIGINT AUTO_INCREMENT` PK, unique `isbn` constraint, timestamps, and `idx_books_title`.
5. **Configuration**:
   - `spring.jpa.hibernate.ddl-auto=validate` — avoids `create`/`create-drop` in normal development and prevents duplicate schema management.
   - `spring.flyway.enabled=true` with `classpath:db/migration`.
   - Credentials injected via environment variables ([`config/.env.example`](./config/.env.example)).

## Running Against a Local MySQL Instance

```bash
export DB_URL="jdbc:mysql://localhost:3306/books_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME="your_mysql_user"
export DB_PASSWORD="your_mysql_password"
export SPRING_PROFILES_ACTIVE="mysql"

cd ../day-35-project-build-day
mvn spring-boot:run
```

## Files in This Folder

- [`README.md`](./README.md)
- [`entity/Book.java`](./entity/Book.java)
- [`repository/BookRepository.java`](./repository/BookRepository.java)
- [`migration/V1__create_books_table.sql`](./migration/V1__create_books_table.sql)
- [`config/application-mysql.properties`](./config/application-mysql.properties)
- [`config/.env.example`](./config/.env.example)
