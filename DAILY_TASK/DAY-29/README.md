# Day 29 — RESTful API Development (Part 2)

Runnable Spring Boot Books API: JSON/XML content negotiation, PUT vs PATCH, authors and nested author-books resources.

## Run
Requirements: Java 17+ and Maven 3.9+.
```bash
mvn spring-boot:run
```
Base URL: `http://localhost:8080/api`. H2 console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:booksdb`, username `sa`, blank password).

## Endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/books` | List books |
| GET | `/books/{id}` | Get one book |
| POST | `/books` | Create a book |
| PUT | `/books/{id}` | Replace all editable book fields |
| PATCH | `/books/{id}` | Update only supplied fields |
| DELETE | `/books/{id}` | Delete a book |
| GET | `/authors` | List authors |
| GET | `/authors/{id}` | Get an author |
| POST | `/authors` | Create an author |
| PUT | `/authors/{id}` | Replace an author |
| DELETE | `/authors/{id}` | Delete an author |
| GET | `/authors/{id}/books` | Nested list of an author's books |

## Content negotiation
For response format, set `Accept: application/json` or `Accept: application/xml`. For request bodies, set `Content-Type: application/json` or `application/xml`. Controller mappings explicitly declare `produces` and `consumes`; Jackson XML is enabled by `jackson-dataformat-xml`.

## PATCH example
```http
PATCH /api/books/1
Content-Type: application/merge-patch+json
Accept: application/json

{"genre":"Classic Fiction"}
```
Only `genre` changes; omitted fields are retained. Supported fields: `title`, `isbn`, `genre`, `publishedYear`, `authorId`. Unknown fields or invalid required values return HTTP 400. Use PUT for full replacement.

## Seed data
Two authors and three books are inserted at startup: R. K. Narayan (Malgudi Days, The Guide) and Jane Austen (Pride and Prejudice). H2 is in-memory, so data resets on restart.

## Postman
Import `postman/Day-29-Books-API.postman_collection.json`. Set `bookId` and `authorId` collection variables if needed. The collection includes JSON/XML GETs, JSON/XML create, PUT, PATCH, delete, and nested resource requests.

## API versioning options
Common approaches: URI path (`/api/v1/books`), query parameter (`/books?version=1`), custom header (`X-API-VERSION: 1`), and vendor media type (`Accept: application/vnd.example.v1+json`). URI versioning is often easiest to understand and document.

## Note
No existing Books API source project was attached or available in the files, so this ZIP is a complete standalone Day 29 implementation rather than a patch to an existing repository. Merge its packages into your existing project if you already started one.
