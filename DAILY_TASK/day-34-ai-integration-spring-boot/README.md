# Day 34 — AI-Assisted Development with Spring Boot (Categories Module)

This task adds a complete, reviewed **Categories CRUD module** to the shared Books API in [`../day-35-project-build-day`](../day-35-project-build-day), documents AI usage honestly in [`AI-USAGE.md`](./AI-USAGE.md), and records 8 reviewed & fixed boilerplate violations.

## Endpoints (`/api/categories`)

| Method | Path | Description | Status Codes |
|--------|------|-------------|--------------|
| `GET` | `/api/categories?page=0&size=10&sort=name,asc` | Paginated list of categories | `200`, `400`, `500` |
| `GET` | `/api/categories/{id}` | Get category by ID | `200`, `404`, `500` |
| `POST` | `/api/categories` | Create a new category | `201`, `400`, `409`, `500` |
| `PUT` | `/api/categories/{id}` | Update category (supports `version`) | `200`, `400`, `404`, `409`, `500` |
| `DELETE` | `/api/categories/{id}` | Delete category by ID | `204`, `404`, `500` |

## Files in This Folder

- [`README.md`](./README.md)
- [`AI-USAGE.md`](./AI-USAGE.md) — Honest disclosure, prompt, overview, and 8 identified & fixed violations
- [`code-review-checklist.md`](./code-review-checklist.md)
- [`category-module/`](./category-module/) — Reference copies of `Category.java`, `CategoryRequest.java`, `CategoryResponse.java`, `CategoryRepository.java`, `CategoryService.java`, `CategoryController.java`, and `V3__create_categories_and_link_books.sql`
