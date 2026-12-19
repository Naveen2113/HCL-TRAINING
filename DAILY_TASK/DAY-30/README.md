# Day 30 — Validation & Error Handling (Books API)

This project extends the Day 29 Books API with request DTO validation, a custom ISBN validator, and a global RFC 7807 `ProblemDetail` exception handler. It uses Java 17, Spring Boot 3.5.9, Maven, and an H2 in-memory database.

## Run

```bash
mvn spring-boot:run
```

Base URL: `http://localhost:8080/api`  
H2 console: `http://localhost:8080/h2-console`  
JDBC URL: `jdbc:h2:mem:booksdb`  
Username: `sa` (blank password)

## Validation added to request DTOs

### BookRequest (POST and PUT `/api/books`)
- `title`: `@NotBlank`, `@Size(max = 200)`
- `isbn`: `@NotBlank`, custom `@ValidIsbn`
- `genre`: `@NotBlank`, `@Size(max = 60)`
- `publishedYear`: `@NotNull`, `@Positive`
- `authorId`: `@NotNull`, `@Positive`

### AuthorRequest (POST and PUT `/api/authors`)
- `name`: `@NotBlank`, `@Size(max = 120)`
- `bio`: optional, `@Size(max = 500)`

### BookPatchRequest (PATCH `/api/books/{id}`)
PATCH fields are optional (null means “not supplied”). Supplied title/genre values cannot be blank and have maximum lengths; ISBN uses `@ValidIsbn`; year and author ID must be positive. At least one field must be supplied.

## Custom ISBN business validator

`@ValidIsbn` uses `IsbnValidator` and accepts ISBN-10 and ISBN-13 values with valid check digits. Spaces and hyphens are ignored. Requiredness is kept separate in DTOs using `@NotBlank`, so the validator treats null as valid for optional PATCH fields.

## Global error handling

`ApiExceptionHandler` is annotated with `@RestControllerAdvice` and returns Spring's `ProblemDetail` response format:
- DTO validation failures: HTTP 400 with an `errors` array containing `field` and `message`.
- Malformed JSON/XML: HTTP 400.
- Missing book/author: HTTP 404.
- Invalid PATCH values or unsupported fields: HTTP 400.
- Duplicate ISBN/database constraint violation: HTTP 409.

### Example invalid request

`POST http://localhost:8080/api/books`

```json
{
  "title": "",
  "isbn": "9780451524930",
  "genre": "Fiction",
  "publishedYear": 0,
  "authorId": -1
}
```

Expected status: `400 Bad Request` and a response similar to:

```json
{
  "type": "https://api.example.com/problems/400",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more request fields are invalid.",
  "errors": [
    { "field": "title", "message": "Title is required" },
    { "field": "isbn", "message": "ISBN must be a valid ISBN-10 or ISBN-13" },
    { "field": "publishedYear", "message": "Published year must be positive" },
    { "field": "authorId", "message": "Author ID must be positive" }
  ]
}
```

The exact order of errors can vary.

## Postman

Import `postman/Day-29-Books-API.postman_collection.json`. It contains the Day 29 requests plus a `Day 30 - Validation and Error Handling` folder with invalid book, invalid author, invalid ISBN, invalid numeric values, and empty PATCH requests. For invalid requests, expect HTTP 400 with `ProblemDetail`; these are intentional negative tests.

## Existing Day 29 features retained

JSON/XML content negotiation, CRUD, PATCH partial updates, nested `/authors/{id}/books`, H2 seed data, and API versioning notes are retained.
