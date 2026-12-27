# Books API Endpoints Reference (Day 31)

Base URL: `http://localhost:8080`
Swagger UI: `http://localhost:8080/swagger-ui/index.html`
OpenAPI JSON: `http://localhost:8080/v3/api-docs` (exported to [`openapi.json`](./openapi.json))

## Books (`/api/books`)

| Method | Path | Description | Request Body | Success Status | Error Statuses |
|--------|------|-------------|--------------|----------------|----------------|
| `GET` | `/api/books` | List all books | — | `200 OK` | `500` |
| `GET` | `/api/books/{id}` | Get book by ID | — | `200 OK` | `404`, `500` |
| `POST` | `/api/books` | Create a new book | `BookRequest` | `201 Created` | `400`, `404`, `409`, `500` |
| `PUT` | `/api/books/{id}` | Replace an existing book | `BookRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `PATCH` | `/api/books/{id}` | Partially update a book | `BookPatchRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `DELETE` | `/api/books/{id}` | Delete a book | — | `204 No Content` | `404`, `500` |

## Authors (`/api/authors`)

| Method | Path | Description | Request Body | Success Status | Error Statuses |
|--------|------|-------------|--------------|----------------|----------------|
| `GET` | `/api/authors` | List all authors | — | `200 OK` | `500` |
| `GET` | `/api/authors/{id}` | Get author by ID | — | `200 OK` | `404`, `500` |
| `POST` | `/api/authors` | Create a new author | `AuthorRequest` | `201 Created` | `400`, `409`, `500` |
| `PUT` | `/api/authors/{id}` | Update an existing author | `AuthorRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `DELETE` | `/api/authors/{id}` | Delete an author | — | `204 No Content` | `404`, `409`, `500` |
| `GET` | `/api/authors/{id}/books` | List books by author | — | `200 OK` | `404`, `500` |

## Content Negotiation

- `Accept: application/json` (default)
- `Accept: application/xml`
- Error responses use RFC 7807 `ProblemDetail` (`application/problem+json`).
