# Day 28 – RESTful API Development

## Objective

Build a RESTful Books API using Spring Boot with in-memory storage. Implement CRUD operations, title-based searching, appropriate HTTP methods and status codes, and verify the endpoints using Postman.

## Tech Stack

- Java 21
- Spring Boot 4.1.3
- Maven 3.10.3
- Spring Web MVC
- Postman
- ConcurrentHashMap for in-memory storage

## Project Structure

```text
day-28-restful-api-development/
├── books-api/
│   ├── src/
│   │   └── main/
│   │       └── java/
│   │           └── com/hcltraining/booksapi/
│   │               ├── BooksApiApplication.java
│   │               ├── controller/
│   │               │   └── BooksController.java
│   │               ├── dto/
│   │               │   ├── BookRequest.java
│   │               │   ├── BookResponse.java
│   │               │   └── BookMapper.java
│   │               ├── model/
│   │               │   └── Book.java
│   │               └── service/
│   │                   └── BookService.java
│   ├── Day 28 - Books API.postman_collection.json
│   └── pom.xml
├── evidence/
└── README.md
```

## Implementation

### 1. Model and DTOs

- `Book` – represents the book data.
- `BookRequest` – receives book details from API requests.
- `BookResponse` – provides book details in API responses.
- `BookMapper` – maps between DTO records and the Book model.

### 2. Service Layer

`BookService` manages books using an in-memory `ConcurrentHashMap` and generates IDs using `AtomicLong`.

Implemented operations:

- Create a book
- Retrieve all books
- Search books by title
- Retrieve a book by ID
- Update a book
- Delete a book

### 3. Controller Layer

`BooksController` exposes the REST endpoints under `/api/books`.

It uses `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestParam`, and `@RequestBody`.

## API Endpoints

Base URL: `http://localhost:8080/api/books`

| Method | Endpoint | Description | Expected status |
|---|---|---|---|
| POST | `/api/books` | Create a book | 201 Created |
| GET | `/api/books` | Retrieve all books | 200 OK |
| GET | `/api/books?title=Clean` | Search by title | 200 OK |
| GET | `/api/books/{id}` | Retrieve a book by ID | 200 OK / 404 Not Found |
| PUT | `/api/books/{id}` | Update a book | 200 OK / 404 Not Found |
| DELETE | `/api/books/{id}` | Delete a book | 204 No Content / 404 Not Found |

### HTTP Response Details

- **201 Created:** Returned when a book is created, with a `Location` header identifying the new resource.
- **200 OK:** Returned for successful retrieval and update operations.
- **204 No Content:** Returned when a book is successfully deleted.
- **404 Not Found:** Returned when the requested book does not exist.

## Running the Application

Open PowerShell in the `books-api` directory.

Build and verify the project:

```powershell
.\mvnw.cmd clean test
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at:

```text
http://localhost:8080
```

## Postman Verification

The API was tested using the Postman Desktop application.

Verified operations:

1. Create a book – `201 Created`
2. Retrieve all books – `200 OK`
3. Search books using a query parameter – `200 OK`
4. Retrieve a book by ID – `200 OK`
5. Update a book – `200 OK`
6. Delete a book – `204 No Content`
7. Verify the deleted book – `404 Not Found`
8. Verify the `Location` header after creation.

The exported Postman collection is included in the `books-api` directory:

`Day 28 - Books API.postman_collection.json`

## Evidence Screenshots

All evidence screenshots are stored in the `evidence` directory.

| No. | Screenshot | Verification |
|---|---|---|
| 01 | `01-create-book-201-created.png` | Create book |
| 02 | `02-get-all-books-200-ok.png` | Retrieve all books |
| 03 | `03-search-books-200-ok.png` | Search by title |
| 04 | `04-get-book-by-id-200-ok.png` | Retrieve book by ID |
| 05 | `05-update-book-200-ok.png` | Update book |
| 06 | `06-delete-book-204-no-content.png` | Delete book |
| 07 | `07-verify-deleted-book-404.png` | Verify deleted book |
| 08 | `08-post-location-header.png` | Verify Location header |

## Learning Outcomes

- Understand REST controller design in Spring Boot.
- Use HTTP methods and request mappings correctly.
- Work with path variables, query parameters, and request bodies.
- Separate API DTOs from the model.
- Use Java records for request and response DTOs.
- Implement a service layer and in-memory data storage.
- Return appropriate HTTP status codes and response headers.
- Test REST endpoints using Postman.

## Completion Checklist

- [x] Spring Boot Books API created.
- [x] CRUD endpoints implemented.
- [x] Title-based search implemented.
- [x] Correct HTTP response status codes implemented.
- [x] `201 Created` response includes a `Location` header.
- [x] Maven build verification successful.
- [x] All seven Postman requests created and exported.
- [x] All eight evidence screenshots captured and organized.
