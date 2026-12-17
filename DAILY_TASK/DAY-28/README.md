# DAY-28: RESTful API Development — Part 1

## Assignment Objective

Build a RESTful Books API using Java and Spring Boot with in-memory storage, proper HTTP methods, status codes, DTO records, a mapping layer, and a Postman collection for testing all endpoints.

## Concepts Covered

- Controllers and request mapping (`@RestController`, `@RequestMapping`)
- Endpoint mapping annotations (`@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`)
- Path variables (`@PathVariable`), query parameters (`@RequestParam`), and request bodies (`@RequestBody`)
- `ResponseEntity` with `Location` header (`201 Created`) and empty body (`204 No Content`)
- Request and response DTOs using Java `record`s vs domain entities
- Separation of layers (`controller`, `service`, `mapper`, `dto`, `entity`, `exception`)

## Technologies Used

- Java 17
- Spring Boot 3.5.10 (Spring Web)
- Maven
- Postman

## Project Structure

```text
DAY-28/
├── README.md
├── DAY-28-Books-API.postman_collection.json
└── books-api/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/hcl/training/booksapi/
        │   │   ├── BooksApiApplication.java
        │   │   ├── controller/
        │   │   │   └── BookController.java
        │   │   ├── dto/
        │   │   │   ├── BookResponse.java
        │   │   │   ├── CreateBookRequest.java
        │   │   │   ├── ErrorResponse.java
        │   │   │   ├── PatchBookRequest.java
        │   │   │   └── UpdateBookRequest.java
        │   │   ├── entity/
        │   │   │   └── Book.java
        │   │   ├── exception/
        │   │   │   ├── BookNotFoundException.java
        │   │   │   └── GlobalExceptionHandler.java
        │   │   ├── mapper/
        │   │   │   └── BookMapper.java
        │   │   └── service/
        │   │       └── BookService.java
        │   └── resources/
        │       └── application.properties
        └── test/
            └── java/com/hcl/training/booksapi/controller/
                └── BookControllerTest.java
```

## API Endpoint Table

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/books` | Create a new book |
| `GET` | `/api/v1/books` | Get all books |
| `GET` | `/api/v1/books/{id}` | Get a book by ID |
| `PUT` | `/api/v1/books/{id}` | Fully update a book by ID |
| `PATCH` | `/api/v1/books/{id}` | Partially update a book by ID |
| `DELETE` | `/api/v1/books/{id}` | Delete a book by ID |
| `GET` | `/api/v1/books/search?title=java` | Search books by title (case-insensitive) |

## How to Run the Application

1. Open a terminal inside `DAILY_TASK/DAY-28/books-api`.
2. Build and run the application using Maven:

```bash
mvn spring-boot:run
```

3. The API server starts on `http://localhost:8080`.

## How to Import and Test the Postman Collection

1. Open Postman and click **Import**.
2. Select `DAY-28/DAY-28-Books-API.postman_collection.json`.
3. Ensure the Spring Boot application is running on `http://localhost:8080`.
4. Run the requests individually or open the collection and click **Run** to execute all 8 requests (CRUD operations, title search, and the 404 not-found check) along with their automated test assertions.

## Expected Status Codes

| Operation | Expected Status | Notes |
|---|---|---|
| Create book (`POST`) | `201 Created` | Includes `Location` header pointing to `/api/v1/books/{id}` |
| Get all books (`GET`) | `200 OK` | Returns JSON array of books |
| Get book by ID (`GET`) | `200 OK` | Returns the matching book |
| Update book (`PUT`) | `200 OK` | Returns the fully updated book |
| Partially update book (`PATCH`) | `200 OK` | Returns the updated book with non-null fields applied |
| Search books (`GET`) | `200 OK` | Returns matching books for the `title` query parameter |
| Delete book (`DELETE`) | `204 No Content` | Returns no response body |
| Book not found (`GET`/`PUT`/`PATCH`/`DELETE`) | `404 Not Found` | Returns structured error JSON |

## Learning Outcome

Learned how to design and implement a layered RESTful API in Spring Boot using in-memory storage, separate request/response Java record DTOs from entities with a dedicated mapper, handle path variables and query parameters, return appropriate HTTP status codes and headers via `ResponseEntity`, and validate all endpoints with automated tests and a Postman collection.
