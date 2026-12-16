# Day 29 – RESTful API Development Part 2

## 1. Overview

This task extends the Books REST API developed on Day 28 by introducing advanced REST API capabilities.

The main objectives are:

- Implement content negotiation to support JSON and XML responses.
- Implement partial resource updates using the HTTP PATCH method.
- Implement nested resources for retrieving books associated with authors.
- Verify the API endpoints using Postman and PowerShell.

## 2. Technologies Used

| Technology | Version / Purpose |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.3 |
| Maven | Maven Wrapper |
| Spring Web MVC | REST API development |
| Jackson XML | 3.1.8 |
| Postman | API testing |

## 3. Project Structure

```text
day-29-restful-api-development/
│
├── books-api/
│   ├── src/
│   │   └── main/
│   │       └── java/
│   │           └── com/hcltraining/booksapi/
│   │               ├── BooksApiApplication.java
│   │               │
│   │               ├── controller/
│   │               │   └── BooksController.java
│   │               │
│   │               ├── dto/
│   │               │   ├── AuthorResponse.java
│   │               │   ├── BookMapper.java
│   │               │   ├── BookPatchRequest.java
│   │               │   ├── BookRequest.java
│   │               │   └── BookResponse.java
│   │               │
│   │               ├── model/
│   │               │   └── Book.java
│   │               │
│   │               └── service/
│   │                   └── BookService.java
│   │
│   ├── Day 28 - Books API.postman_collection.json
│   ├── Day 29 - Books API.postman_collection.json
│   ├── pom.xml
│   └── mvnw.cmd
│
├── evidence/
└── README.md
```

## 4. Features Implemented

### 4.1 Content Negotiation – JSON and XML

Content negotiation allows clients to request responses in different formats using the HTTP Accept header.

Supported formats:

**JSON response**

```http
Accept: application/json
```

**XML response**

```http
Accept: application/xml
```

The Books API uses Spring MVC response handling and Jackson XML serialization to return the requested representation.

### 4.2 PATCH – Partial Resource Update

The PATCH method updates only the fields supplied by the client.

Unlike PUT, which replaces the resource representation, PATCH preserves fields that are not included in the request.

Example request:

```http
PATCH /api/books/1
Content-Type: application/json
Accept: application/json
```

Request body:

```json
{
  "price": 699.00
}
```

Expected behavior:

- Update the book price to 699.00.
- Preserve the existing title.
- Preserve the existing author.
- Preserve the existing ISBN.

The implementation uses `BookPatchRequest` and the service-layer patch method to apply only non-null fields.

### 4.3 Nested Author Resources

Nested resources provide access to books associated with a particular author.

The implementation includes:

- Retrieve all authors.
- Retrieve books belonging to a specific author.

Example endpoints:

```http
GET /api/authors
GET /api/authors/1/books
```

Author IDs are assigned by the service layer and associated with books through their author names.

## 5. API Endpoints

Base URL:

```text
http://localhost:8080
```

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/books` | Create a new book |
| GET | `/api/books` | Retrieve all books |
| GET | `/api/books?title=Java` | Search books by title |
| GET | `/api/books/{id}` | Retrieve a book by ID |
| PUT | `/api/books/{id}` | Update a complete book |
| PATCH | `/api/books/{id}` | Partially update a book |
| DELETE | `/api/books/{id}` | Delete a book |
| GET | `/api/authors` | Retrieve all authors |
| GET | `/api/authors/{authorId}/books` | Retrieve books by author ID |

## 6. Example API Requests

### Create a Book

```http
POST /api/books
Content-Type: application/json
Accept: application/json
```

```json
{
  "title": "Java Programming",
  "author": "James Gosling",
  "isbn": "9780134685991",
  "price": 599.00
}
```

### Retrieve Books as JSON

```http
GET /api/books
Accept: application/json
```

### Retrieve Books as XML

```http
GET /api/books
Accept: application/xml
```

### Partially Update a Book

```http
PATCH /api/books/1
Content-Type: application/json
Accept: application/json
```

```json
{
  "price": 699.00
}
```

### Retrieve Books by Author

```http
GET /api/authors/1/books
Accept: application/json
```

## 7. How to Run the Application

### Prerequisites

- Java 21 installed.
- Maven Wrapper included in the project.
- Postman for API testing.

### Step 1: Navigate to the Application

Open PowerShell in the `books-api` directory.

### Step 2: Start the Spring Boot Application

```powershell
.\mvnw.cmd spring-boot:run
```

### Step 3: Access the API

The application runs at:

```text
http://localhost:8080
```

### Step 4: Run Maven Verification

Open another PowerShell terminal in the `books-api` directory and execute:

```powershell
.\mvnw.cmd test
```

## 8. API Testing and Verification

The following scenarios were manually verified:

| No. | Test Scenario | Expected Result | Verification |
|---|---|---|---|
| 1 | Create a book | HTTP 201 Created | Passed |
| 2 | Retrieve books as JSON | HTTP 200 OK | Passed |
| 3 | Retrieve books as XML | HTTP 200 OK | Passed |
| 4 | Partially update a book using PATCH | Only supplied fields change | Passed |
| 5 | Verify unchanged book fields | Existing values are preserved | Passed |
| 6 | Retrieve all authors | Author information returned | Passed |
| 7 | Retrieve books by author ID | Associated books returned | Passed |

### PATCH Verification

Before PATCH:

```text
Title:  Java Programming
Author: James Gosling
ISBN:   9780134685991
Price:  599.00
```

PATCH request:

```json
{
  "price": 699.00
}
```

After PATCH:

```text
Title:  Java Programming
Author: James Gosling
ISBN:   9780134685991
Price:  699.00
```

This confirms that the partial update changed the price without overwriting the other fields.

## 9. Postman Collection

The updated Postman collection is available at:

```text
books-api/Day 29 - Books API.postman_collection.json
```

It contains requests for:

1. Create Book
2. Get All Books – JSON
3. Get All Books – XML
4. Search Books
5. Get Book by ID
6. Update Book – PUT
7. Partial Update Book – PATCH
8. Get All Authors
9. Get Books by Author ID
10. Delete Book
11. Verify Deleted Book

Import this collection into Postman to execute the API requests.

Run requests in sequence when using a fresh application instance, because the application uses an in-memory data store.

## 10. Evidence Screenshots

The evidence directory contains screenshots of the implementation and manual API verification.

```text
evidence/
├── 01-post-book-201-created.png
├── 02-get-books-json.png
├── 03-get-books-xml.png
├── 04-patch-partial-update.png
├── 05-get-authors.png
└── 06-get-books-by-author.png
```

## 11. Key Learnings

Through this task, I learned:

- How HTTP content negotiation works using the Accept header.
- How to configure an API to return JSON and XML representations.
- The difference between PUT and PATCH.
- How to implement partial updates without overwriting existing values.
- How to design and implement nested REST resource endpoints.
- How to verify REST API behavior using Postman and PowerShell.

## 12. Conclusion

Day 29 successfully extends the Books REST API with JSON/XML content negotiation, PATCH-based partial updates, and nested author resource endpoints.

The implementation was compiled and manually verified through API requests. The updated Postman collection and evidence screenshots are included in the project deliverables.