# Swagger API Demonstration Guide — Student Management REST API

This guide walks through opening, running, and demonstrating all endpoints, validations, and centralized exception handling for the **Assignment-6 Student Management REST API** using **Swagger UI**.

---

## 1. How to Open the Project

1. Open your IDE (VS Code / IntelliJ IDEA / Eclipse / Spring Tool Suite).
2. Open the Maven project folder:
   ```text
   HCL-TRAINING/ASSIGNMENT/ASSIGNMENT-6/student-management
   ```
3. Verify the key entry points and packages:
   - **Main class**: `src/main/java/com/hcl/studentmanagement/StudentManagementApplication.java`
   - **Controller**: `src/main/java/com/hcl/studentmanagement/controller/StudentController.java`
   - **OpenAPI config**: `src/main/java/com/hcl/studentmanagement/config/OpenApiConfig.java`
   - **Sample data seeder**: `src/main/java/com/hcl/studentmanagement/config/DataInitializer.java`
   - **Exception handler**: `src/main/java/com/hcl/studentmanagement/exception/GlobalExceptionHandler.java`
   - **Configuration**: `src/main/resources/application.properties`

---

## 2. How to Start the Application

### Option A: Using Maven CLI
Navigate to the project directory and run:

```powershell
cd "C:\Users\DEVAPRAKASAM\OneDrive\Desktop\HCL-TRAINING\ASSIGNMENT\ASSIGNMENT-6\student-management"
mvn spring-boot:run
```

> **Note:** If `mvn` is not in your system `PATH`, run the Maven binary directly:
> ```powershell
> & "C:\Users\DEVAPRAKASAM\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd" spring-boot:run
> ```

### Option B: Using the Packaged JAR
```powershell
mvn clean package
java -jar target\student-management-1.0.0.jar
```

### Option C: From Your IDE
Run `StudentManagementApplication.main(String[] args)` as a Java / Spring Boot application.

### Startup Verification
When started, the application runs on port **8080** using an H2 in-memory database (`jdbc:h2:mem:studentdb`). `DataInitializer` automatically seeds 3 initial records (if not already present):
1. `Priya Sharma` (`priya@example.com`)
2. `Karthik Raj` (`karthik@example.com`)
3. `Meena Sundaram` (`meena@example.com`)

---

## 3. How to Open Swagger UI & OpenAPI Spec

- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI 3 JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- **H2 Web Console** *(optional)*: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:studentdb`, Username: `sa`, Password: empty)

On the Swagger UI page, you will see:
- **Title**: `Student Management REST API`
- **Version**: `1.0.0`
- **Description**: `REST API for managing student records.`
- **Tag**: `Student Management` containing all 6 endpoints.

---

## 4. Live Demonstration Steps in Swagger UI

Follow these steps in order during your technical review:

### Step 1: Execute `POST /api/students` (Create Student)
1. Expand **`POST /api/students`**.
2. Click **Try it out**.
3. Use this request body:
   ```json
   {
     "name": "Arun Kumar",
     "email": "arun@example.com",
     "age": 22,
     "department": "Computer Science",
     "phoneNumber": "9876543210"
   }
   ```
4. Click **Execute**.
5. **Expected HTTP Status**: `201 Created`
6. Note the returned `id` (for example, `4`) for the next steps.

---

### Step 2: Execute `GET /api/students` (Retrieve All Students)
1. Expand **`GET /api/students`**.
2. Click **Try it out** -> **Execute**.
3. **Expected HTTP Status**: `200 OK`
4. Verify the response array contains the 3 seeded students plus **Arun Kumar**.

---

### Step 3: Execute `GET /api/students/{id}` (Retrieve Student by ID)
1. Expand **`GET /api/students/{id}`**.
2. Click **Try it out**.
3. Enter the `id` created in Step 1 (e.g., `4`).
4. Click **Execute**.
5. **Expected HTTP Status**: `200 OK` with Arun Kumar's student record.

---

### Step 4: Execute `PUT /api/students/{id}` (Full Update)
1. Expand **`PUT /api/students/{id}`**.
2. Click **Try it out**.
3. Enter the `id` (e.g., `4`).
4. Enter the complete updated JSON payload:
   ```json
   {
     "name": "Arun Kumar S",
     "email": "arun.kumar@example.com",
     "age": 23,
     "department": "Information Technology",
     "phoneNumber": "9123456789"
   }
   ```
5. Click **Execute**.
6. **Expected HTTP Status**: `200 OK` with all updated fields reflected.

---

### Step 5: Execute `PATCH /api/students/{id}` (Partial Update)
1. Expand **`PATCH /api/students/{id}`**.
2. Click **Try it out**.
3. Enter the `id` (e.g., `4`).
4. Enter only the field you want to update:
   ```json
   {
     "department": "Artificial Intelligence"
   }
   ```
5. Click **Execute**.
6. **Expected HTTP Status**: `200 OK` — only `department` changes to `"Artificial Intelligence"`, while `name`, `email`, `age`, and `phoneNumber` remain preserved.

---

### Step 6: Execute `DELETE /api/students/{id}` (Delete Student)
1. Expand **`DELETE /api/students/{id}`**.
2. Click **Try it out**.
3. Enter the `id` (e.g., `4`).
4. Click **Execute**.
5. **Expected HTTP Status**: `204 No Content` (empty response body).

---

## 5. Demonstrating Validation Errors and Exceptions

### A. Bean Validation Errors (`400 Bad Request`)
In **`POST /api/students`**, click **Try it out** and send an invalid payload testing all 5 validation rules at once:

```json
{
  "name": "",
  "email": "invalid-email",
  "age": 15,
  "department": "",
  "phoneNumber": "123"
}
```

- **Expected HTTP Status**: `400 Bad Request`
- **Expected Response Shape**: Standardized `ErrorResponse` JSON with `status: 400`, `message: "Validation failed for one or more fields"`, and `validationErrors` listing clear messages for `name`, `email`, `age`, `department`, and `phoneNumber`.

### B. Resource Not Found (`404 Not Found`)
In **`GET /api/students/{id}`**, enter a non-existing ID such as `9999` and click **Execute**.
- **Expected HTTP Status**: `404 Not Found`
- **Expected Response**: `ErrorResponse` JSON with `"message": "Student not found with id: 9999"`.

### C. Duplicate Email Conflict (`409 Conflict`)
In **`POST /api/students`**, send a payload with an email that already exists (e.g., `"priya@example.com"`):
```json
{
  "name": "Priya Duplicate",
  "email": "priya@example.com",
  "age": 21,
  "department": "Information Technology",
  "phoneNumber": "9876543211"
}
```
- **Expected HTTP Status**: `409 Conflict`
- **Expected Response**: `ErrorResponse` JSON with `"message": "A student with email 'priya@example.com' already exists"`.

---

## 6. Expected HTTP Status Codes Summary

| Method | Endpoint | Success Status | Error Status Codes |
|---|---|---|---|
| `GET` | `/api/students` | `200 OK` | — |
| `GET` | `/api/students/{id}` | `200 OK` | `400 Bad Request`, `404 Not Found` |
| `POST` | `/api/students` | `201 Created` | `400 Bad Request`, `409 Conflict` |
| `PUT` | `/api/students/{id}` | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/students/{id}` | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/students/{id}` | `204 No Content` | `400 Bad Request`, `404 Not Found` |

---

## 7. Short Technical Review Explanation (Speaking Script)

> "This is my Student Management REST API built with Spring Boot 3, Spring Data JPA, H2 in-memory database, Bean Validation, and Springdoc OpenAPI.
>
> The application follows a clean layered architecture: `StudentController` exposes six RESTful endpoints under `/api/students` using separate DTOs (`StudentRequestDTO` for POST/PUT, `StudentPatchDTO` for partial PATCH updates, and `StudentResponseDTO` for responses) so the JPA entity is never exposed directly.
>
> `StudentServiceImpl` handles business logic including case-insensitive email uniqueness checks and entity mapping via `StudentMapper`. Any validation errors, missing IDs, or duplicate emails are caught by `GlobalExceptionHandler` using `@RestControllerAdvice` and converted into a consistent `ErrorResponse` structure with `400`, `404`, or `409` status codes.
>
> Finally, Springdoc OpenAPI (`OpenApiConfig` plus `@Tag`, `@Operation`, `@Parameter`, `@ApiResponse`, and `@Schema` annotations) automatically generates the OpenAPI 3 specification at `/v3/api-docs` and the interactive Swagger UI at `/swagger-ui/index.html`, allowing live testing of every endpoint."
