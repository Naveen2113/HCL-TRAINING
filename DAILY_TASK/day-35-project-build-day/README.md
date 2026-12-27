# Day 35 — Consolidated Books API (Service 1)

This folder contains the **single consolidated, runnable Spring Boot Books API** evolving [`../DAY-30`](../DAY-30) across Days 31–35.

## Stack

- Java `17`
- Spring Boot `3.5.9` (Web, Data JPA, Validation, Test)
- `springdoc-openapi-starter-webmvc-ui` `2.8.6`
- Flyway `11.7.2` (`flyway-core`, `flyway-mysql`)
- MySQL Connector/J `9.5.0` (for `mysql` profile)
- H2 `2.3.232` (`MODE=MySQL`, for local `dev` and `test` profiles when MySQL is absent)
- Jackson XML (`jackson-dataformat-xml`)
- JUnit 5, Mockito, MockMvc, `@SpringBootTest`

## Architecture

```
src/main/java/com/example/booksapi/
├── BooksApiApplication.java
├── config/          # OpenApiConfig, DataSeeder (!test profile)
├── controller/      # BookController, AuthorController, CategoryController
├── dto/             # Immutable request/response records + PagedResponse<T>
├── exception/       # ApiExceptionHandler (RFC 7807 ProblemDetail), custom exceptions
├── model/           # Author, Book, BorrowRecord, Category (all with @Version where mutable)
├── repository/      # AuthorRepository, BookRepository, BorrowRecordRepository, CategoryRepository
├── service/         # AuthorService, BookService, BorrowService, CategoryService
└── validation/      # @ValidIsbn, IsbnValidator

src/main/resources/
├── application.properties
├── application-dev.properties    # H2 MODE=MySQL + Flyway + ddl-auto=validate
├── application-mysql.properties  # MySQL env-var config + Flyway + ddl-auto=validate
└── db/migration/
    ├── V1__create_books_table.sql
    ├── V2__create_authors_and_link_books.sql
    └── V3__create_categories_and_link_books.sql
```

## API Endpoints (10 paths, 21 operations)

- **Books:** `GET /api/books` (paged/sorted), `GET /api/books/search`, `GET /api/books/{id}`, `POST /api/books`, `PUT /api/books/{id}`, `PATCH /api/books/{id}`, `DELETE /api/books/{id}`
- **Borrowing:** `POST /api/books/{id}/borrows`, `POST /api/books/{id}/returns`, `GET /api/books/{id}/borrows`
- **Authors:** `GET /api/authors`, `GET /api/authors/{id}`, `POST /api/authors`, `PUT /api/authors/{id}`, `DELETE /api/authors/{id}`, `GET /api/authors/{id}/books`
- **Categories:** `GET /api/categories` (paged/sorted), `GET /api/categories/{id}`, `POST /api/categories`, `PUT /api/categories/{id}`, `DELETE /api/categories/{id}`

## Documentation & Evidence

- Swagger UI: `http://localhost:8080/swagger-ui/index.html` (or `/swagger-ui.html`)
- OpenAPI JSON: `http://localhost:8080/v3/api-docs` (exported to [`openapi.json`](./openapi.json) — OpenAPI `3.1.0`, `10` paths, `21` operations, `12` schemas, `0` validation errors)
- [`FINAL-CODE-REVIEW-CHECKLIST.md`](./FINAL-CODE-REVIEW-CHECKLIST.md)
- [`REVIEW-REPORT.md`](./REVIEW-REPORT.md)
- [`TEST-RESULTS.md`](./TEST-RESULTS.md) (`24 / 24` passing)

## Related Day Folders

- Day 31: [`../day-31-api-documentation`](../day-31-api-documentation)
- Day 32: [`../day-32-spring-data-jpa`](../day-32-spring-data-jpa)
- Day 33: [`../day-33-spring-data-jpa-part-2`](../day-33-spring-data-jpa-part-2)
- Day 34: [`../day-34-ai-integration-spring-boot`](../day-34-ai-integration-spring-boot)

## Run Instructions

### Local dev profile (H2 in MySQL compatibility mode + Flyway)

```bash
cd DAILY_TASK/day-35-project-build-day
mvn spring-boot:run
```

### MySQL profile

Copy `.env.example` values into environment variables (never hardcode passwords):

```bash
export DB_URL="jdbc:mysql://localhost:3306/books_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME="your_mysql_user"
export DB_PASSWORD="your_mysql_password"
export SPRING_PROFILES_ACTIVE="mysql"
mvn spring-boot:run
```

### Run tests & build

```bash
mvn test
mvn clean package
```
