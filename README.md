# Task Management API

A RESTful Task Management API built with **Java Spring Boot** and **Gradle**, following **Domain-Driven Design (DDD)** principles and **Test-Driven Development (TDD)** practices.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Language |
| Spring Boot 3.4.1 | Framework |
| Gradle | Build tool |
| Spring Data JPA | Data persistence |
| H2 Database | In-memory database |
| Lombok | Boilerplate reduction |
| SpringDoc OpenAPI 2.8.4 | Swagger API documentation |
| JUnit 5 + Mockito | Testing |

---

## Features

- CRUD operations for tasks (Create, Read, Update, Delete)
- Pagination and filtering by status on the list endpoint
- Date validation — due dates must be today or in the future
- Swagger UI for interactive API documentation
- Centralized exception handling with meaningful error responses
- Comprehensive unit and integration tests

---

## Project Structure

```
src/main/java/com/satcom/task_management/
├── config/
│ └── OpenApiConfig.java # Swagger/OpenAPI configuration
├── controller/
│ ├── TaskApi.java # API interface with Swagger annotations
│ └── TaskController.java # REST controller
├── dto/
│ ├── PaginatedResponse.java # Custom paginated response DTO
│ ├── TaskRequest.java # Create task request DTO
│ ├── TaskResponse.java # Task response DTO
│ └── TaskUpdateRequest.java # Update task request DTO
├── exception/
│ ├── GlobalExceptionHandler.java # Centralized exception handling
│ └── TaskNotFoundException.java # Custom 404 exception
├── model/
│ ├── Task.java # JPA entity
│ └── TaskStatus.java # Enum: PENDING, IN_PROGRESS, DONE
├── repository/
│ └── TaskRepository.java # Spring Data JPA repository
├── service/
│ ├── TaskService.java # Service interface
│ └── TaskServiceImpl.java # Service implementation
└── TaskManagementApplication.java # Application entry point

src/test/java/com/satcom/task_management/
├── controller/
│ └── TaskControllerTest.java # Controller unit tests (MockMvc)
├── integration/
│ └── TaskApiIntegrationTest.java # End-to-end integration tests
├── model/
│ ├── TaskStatusTest.java # Enum unit tests
│ └── TaskTest.java # Entity unit tests
├── service/
│ └── TaskServiceImplTest.java # Service unit tests (Mockito)
└── TaskManagementApplicationTests.java
```
---

## API Endpoints

| Method | Endpoint | Description | Status Code |
|---|---|---|---|
| POST | /tasks | Create a new task | 201 Created |
| GET | /tasks/{id} | Get a task by ID | 200 OK |
| PUT | /tasks/{id} | Update a task | 200 OK |
| DELETE | /tasks/{id} | Delete a task | 204 No Content |
| GET | /tasks | List all tasks (sorted by due date) | 200 OK |
| GET | /tasks?page=0&size=10&status=PENDING | List tasks with pagination and filtering | 200 OK |

---

## Getting Started

### Prerequisites

- Java 17+
- Gradle 8+

### Run the Application

```bash
./gradlew bootRun
```

The application starts at **http://localhost:8080**

### Run Tests

```bash
./gradlew test
```

---

## API Documentation

Once the application is running:

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON:** [http://localhost:8080/api-docs](http://localhost:8080/api-docs)
- **H2 Console:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:taskdb`)

---

## Request & Response Examples

### Create Task

**Request:**
```http
POST /tasks
Content-Type: application/json
```
```json
{
"title": "Complete Spring Boot API",
"description": "Finish implementing REST endpoints with pagination",
"status": "PENDING",
"dueDate": "2026-12-31"
}
```


**Response:** 201 Created
```json
{
"id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
"title": "Complete Spring Boot API",
"description": "Finish implementing REST endpoints with pagination",
"status": "PENDING",
"dueDate": "2026-12-31"
}
```

### List Tasks with Pagination & Filtering

**Request:**
```http
GET /tasks?page=0&size=5&status=PENDING
```

**Response:** '200 OK'
```json
{
"content": [
 {
 "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
 "title": "Complete Spring Boot API",
 "description": "Finish implementing REST endpoints",
 "status": "PENDING",
 "dueDate": "2026-12-31"
 }
],
"page": 0,
"size": 5,
"totalElements": 1,
"totalPages": 1
}
```


### Update Task

**Request:**
```http
PUT /tasks/{id}
Content-Type: application/json
```
```json
{
"title": "Updated Title",
"status": "DONE"
}
```


### Error Response

```json
{
"timestamp": "2026-06-14T02:00:00",
"status": 404,
"error": "Not Found",
"message": "Task not found with id: abc-123"
}
```

---

## Validation Rules

| Field | Rule |
|---|---|
| `title` | Required, cannot be blank |
| `dueDate` | Required, must be today or a future date |
| `status` | Optional — defaults to PENDING. Accepts: PENDING, IN_PROGRESS, DONE |
| `description` | Optional |

---

## Architecture

The project follows **Domain-Driven Design (DDD)** with clear separation of concerns:

```
Controller Layer → Service Layer → Repository Layer → Database
  (REST API) (Business Logic) (Data Access) (H2)
```

- **Controller** handles HTTP requests/responses
- **Service** contains business logic and DTO-entity mapping
- **Repository** interfaces with the database via Spring Data JPA
- **DTOs** separate the API contract from the internal domain model
- **Exception Handler** provides consistent error responses

---

## Testing

The project includes **54 tests** covering:

- **Model tests** — Entity and enum validation
- **Service tests** — Business logic with mocked repository
- **Controller tests** — HTTP layer with MockMvc
- **Integration tests** — Full end-to-end API testing with real database