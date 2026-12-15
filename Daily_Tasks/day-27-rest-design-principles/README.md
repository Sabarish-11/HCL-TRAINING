# Day 27 - REST Design Principles

## Objective

Understand and apply REST API design principles, including HTTP methods, status codes, resource naming, idempotency, and statelessness.

## Daily Hands-on Task: School Library API Design

### 1. Overview

**Application:** School Library Management System

**Base URL:** `/api/v1`

The School Library API allows users to manage books, library members, book loans, and reservations using RESTful endpoints.

### 2. Resources

The API uses the following resources:

| Resource | Description |
|---|---|
| Books | Manages the library's book collection. |
| Members | Manages registered library members. |
| Loans | Manages book borrowing and returns. |
| Reservations | Manages book reservation requests. |

### 3. REST API Design Table

All endpoints use the base path `/api/v1`.

| HTTP Method | Endpoint | Purpose | Success Status |
|---|---|---|---|
| GET | `/api/v1/books` | Retrieve all books | 200 OK |
| GET | `/api/v1/books/{bookId}` | Retrieve a specific book | 200 OK |
| POST | `/api/v1/books` | Add a new book | 201 Created |
| PUT | `/api/v1/books/{bookId}` | Replace an existing book | 200 OK |
| PATCH | `/api/v1/books/{bookId}` | Partially update a book | 200 OK |
| DELETE | `/api/v1/books/{bookId}` | Delete a book | 204 No Content |
| GET | `/api/v1/members` | Retrieve all members | 200 OK |
| POST | `/api/v1/members` | Register a new member | 201 Created |
| GET | `/api/v1/members/{memberId}/loans` | Retrieve loans of a member | 200 OK |
| POST | `/api/v1/loans` | Create a book loan | 201 Created |
| GET | `/api/v1/loans/{loanId}` | Retrieve a specific loan | 200 OK |
| POST | `/api/v1/loans/{loanId}/returns` | Record the return of a loan | 201 Created |
| POST | `/api/v1/reservations` | Create a book reservation | 201 Created |
| GET | `/api/v1/reservations/{reservationId}` | Retrieve a reservation | 200 OK |
| DELETE | `/api/v1/reservations/{reservationId}` | Cancel a reservation | 204 No Content |

### 4. Request and Response Examples

#### A. Add a New Book

**Request:**

`POST /api/v1/books`

```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "totalCopies": 5,
  "availableCopies": 5
}
```

**Response: 201 Created**

```json
{
  "bookId": 101,
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "totalCopies": 5,
  "availableCopies": 5
}
```

#### B. Retrieve a Book

**Request:**

`GET /api/v1/books/101`

**Response: 200 OK**

```json
{
  "bookId": 101,
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "totalCopies": 5,
  "availableCopies": 5
}
```

#### C. Partially Update a Book

**Request:**

`PATCH /api/v1/books/101`

```json
{
  "availableCopies": 4
}
```

**Response: 200 OK**

```json
{
  "bookId": 101,
  "title": "Clean Code",
  "availableCopies": 4
}
```

#### D. Create a Book Loan

**Request:**

`POST /api/v1/loans`

```json
{
  "bookId": 101,
  "memberId": 201,
  "loanDate": "2026-12-15",
  "dueDate": "2026-12-29"
}
```

**Response: 201 Created**

```json
{
  "loanId": 301,
  "bookId": 101,
  "memberId": 201,
  "loanDate": "2026-12-15",
  "dueDate": "2026-12-29",
  "status": "ACTIVE"
}
```

#### E. Delete a Book

**Request:**

`DELETE /api/v1/books/101`

**Response: 204 No Content**

The book is deleted successfully. No response body is returned.

A book with active loans should not be deleted. The API can return `409 Conflict` when deletion is prevented by existing loans.

### 5. HTTP Status Codes

| Status Code | Meaning | Example |
|---|---|---|
| 200 OK | Request completed successfully | Retrieve or update a book |
| 201 Created | A new resource was created | Add a book or create a loan |
| 204 No Content | Request succeeded without a response body | Delete a book |
| 400 Bad Request | Request contains invalid syntax or data | Invalid JSON |
| 401 Unauthorized | Authentication is required or invalid | Missing authentication |
| 403 Forbidden | User is authenticated but not permitted | Restricted operation |
| 404 Not Found | Requested resource does not exist | Book ID not found |
| 409 Conflict | Request conflicts with the current resource state | Delete a book with active loans |
| 422 Unprocessable Content | Request is syntactically valid but fails validation | Invalid ISBN or business rule |
| 500 Internal Server Error | Unexpected server-side failure | Unhandled server error |

### 6. Critique of 10 Badly Designed Endpoints

The following examples show poorly designed endpoints and their RESTful corrections.

| No. | Bad Endpoint | Correct Endpoint | Reason |
|---|---|---|---|
| 1 | `GET /deleteBook?id=5` | `DELETE /api/v1/books/5` | GET must not perform deletion. |
| 2 | `GET /getAllBooks` | `GET /api/v1/books` | Use resource names instead of action names. |
| 3 | `POST /createBook` | `POST /api/v1/books` | POST creates a resource in the collection. |
| 4 | `GET /getBookById/5` | `GET /api/v1/books/5` | Avoid unnecessary action words. |
| 5 | `POST /updateBook/5` | `PUT /api/v1/books/5` | Use PUT for complete replacement. |
| 6 | `GET /issueBook?bookId=5` | `POST /api/v1/loans` | Creating a loan changes server state. |
| 7 | `GET /searchMembers?name=Raj` | `GET /api/v1/members?name=Raj` | Use query parameters for filtering a collection. |
| 8 | `POST /removeMember/5` | `DELETE /api/v1/members/5` | Use DELETE to remove a resource. |
| 9 | `GET /returnBook/5` | `POST /api/v1/loans/5/returns` | Returning a book is a state-changing operation. |
| 10 | `GET /cancelReservation/10` | `DELETE /api/v1/reservations/10` | Use DELETE to cancel a reservation resource. |

## 7. Important REST Design Principles

### A. Resources vs. Actions

- REST APIs represent data as resources.
- Resources are identified using URLs.
- Use nouns instead of action names in resource URLs.
- Example: `/api/v1/books` instead of `/api/v1/getBooks`.

### B. Resource Naming

- Use plural nouns for collection resources.
- Use lowercase letters.
- Separate nested resources using path segments.
- Use IDs to identify individual resources.
- Keep URLs consistent and meaningful.

Examples:

- `/api/v1/books`
- `/api/v1/members`
- `/api/v1/members/201/loans`

### C. HTTP Methods

| Method | Purpose | Safe | Idempotent |
|---|---|---|---|
| GET | Retrieve a resource | Yes | Yes |
| POST | Create a resource or perform an operation | No | Not guaranteed |
| PUT | Replace a resource | No | Yes |
| PATCH | Partially update a resource | No | Not guaranteed |
| DELETE | Remove a resource | No | Yes |

**Safe method:** A method is safe when it does not intentionally change server state.

**Idempotent method:** A method is idempotent when repeating the same request has the same intended effect as making it once.

### D. Idempotency

- GET is idempotent because retrieving the same resource repeatedly does not change its state.
- PUT is idempotent because repeating the same replacement produces the same intended resource state.
- DELETE is idempotent because deleting the same resource repeatedly has the same intended final state.
- POST is generally not idempotent because repeating a request may create multiple resources.
- PATCH is not guaranteed to be idempotent; its behavior depends on the update operation.

### E. Statelessness

- Every client request must contain the information required to process it.
- The server should not depend on stored client session state between requests.
- Authentication information can be provided through request headers.
- Statelessness improves scalability and simplifies server management.

### F. API Versioning

Use version numbers in the URL to manage API changes.

Example:

- `/api/v1/books`
- `/api/v2/books`

Versioning helps introduce changes while maintaining compatibility with existing clients.

### G. HATEOAS Awareness

HATEOAS stands for Hypermedia as the Engine of Application State.

It allows API responses to provide links to related actions or resources.

Example:

```json
{
  "bookId": 101,
  "title": "Clean Code",
  "links": {
    "self": "/api/v1/books/101",
    "loans": "/api/v1/books/101/loans"
  }
}
```

Clients can use the links in the response to discover related API operations.

## 8. Verification Checklist

- [x] Identified the main School Library resources.
- [x] Designed RESTful URLs for the resources.
- [x] Used appropriate HTTP methods.
- [x] Included suitable success status codes.
- [x] Added request and response JSON examples.
- [x] Explained common HTTP status codes.
- [x] Critiqued and corrected 10 badly designed endpoints.
- [x] Explained resource naming conventions.
- [x] Explained safe and idempotent methods.
- [x] Explained REST statelessness.
- [x] Included API versioning and HATEOAS awareness.

## 9. Learning Outcomes

After completing this task, I can:

1. Explain the fundamentals of REST API design.
2. Identify resources and design meaningful RESTful URLs.
3. Select appropriate HTTP methods for API operations.
4. Choose suitable HTTP status codes.
5. Understand idempotency and safe HTTP methods.
6. Explain the stateless nature of REST APIs.
7. Identify and correct poorly designed API endpoints.
8. Understand API versioning and HATEOAS.

## 10. Git Commit

**Commit Message:**

`day-27: rest-design-principles`

---

**Task:** Day 27 - REST Design Principles  
**Module:** Module 6  
**Sprint:** Sprint 3  
**Week:** Week 5  
**Deliverable:** School Library REST API Design Table and Endpoint Critique
