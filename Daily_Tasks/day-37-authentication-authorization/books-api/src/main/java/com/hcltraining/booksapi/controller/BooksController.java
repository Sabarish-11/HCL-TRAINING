package com.hcltraining.booksapi.controller;

import com.hcltraining.booksapi.dto.AuthorResponse;
import com.hcltraining.booksapi.dto.BookMapper;
import com.hcltraining.booksapi.dto.BookPatchRequest;
import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.dto.BookResponse;
import com.hcltraining.booksapi.dto.BookPageResponse;
import com.hcltraining.booksapi.dto.BorrowResponse;
import com.hcltraining.booksapi.dto.ProblemDetailResponse;
import com.hcltraining.booksapi.model.Book;
import com.hcltraining.booksapi.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api")
@Tag(name = "Books and authors", description = "Manage books and browse authors. JSON and XML representations are supported where indicated.")
public class BooksController {

    private final BookService bookService;

    public BooksController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping(
            value = "/books",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE,
                    MediaType.APPLICATION_PROBLEM_JSON_VALUE}
    )
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a book", description = "Creates a book after validating required fields and the ISBN checksum. Returns a Location header for the new resource.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created", content = @Content(schema = @Schema(implementation = BookResponse.class), examples = @ExampleObject(value = "{\"id\":1,\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"isbn\":\"9780134685991\",\"price\":45.00}"))),
            @ApiResponse(responseCode = "400", description = "Invalid fields, ISBN, or malformed JSON", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetailResponse.class), examples = @ExampleObject(value = "{\"type\":\"about:blank\",\"title\":\"Request validation failed\",\"status\":400,\"detail\":\"One or more request fields are invalid.\",\"instance\":\"/api/books\",\"fieldErrors\":[{\"field\":\"title\",\"message\":\"Title is required\"}]}")))
    })
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody BookRequest request) {

        Book createdBook = bookService.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdBook.id())
                .toUri();

        return ResponseEntity.created(location)
                .body(BookMapper.toResponse(createdBook));
    }

    @GetMapping(
            value = "/books",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "List or search books", description = "Returns all books, or filters by a title substring when title is supplied. Responds as JSON or XML according to Accept.")
    @ApiResponse(responseCode = "200", description = "Books returned", content = @Content(array = @ArraySchema(schema = @Schema(implementation = BookResponse.class)), examples = @ExampleObject(value = "[{\"id\":1,\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"isbn\":\"9780134685991\",\"price\":45.00}]")))
    public ResponseEntity<List<BookResponse>> getBooks(
            @Parameter(description = "Optional case-insensitive title search", example = "Effective") @RequestParam(required = false) String title) {

        List<Book> books = (title == null || title.isBlank())
                ? bookService.findAll()
                : bookService.searchByTitle(title);

        List<BookResponse> response = books.stream()
                .map(BookMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping(value = "/books/page", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Page and sort books", description = "Returns a page of books. Sort fields are id, title, author, and price.")
    public ResponseEntity<BookPageResponse> getBooksPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String title) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page must be nonnegative and size must be between 1 and 100");
        }
        String entityField = switch (sort.toLowerCase()) {
            case "id" -> "id";
            case "title" -> "title";
            case "author" -> "authorName";
            case "price" -> "price";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "sort must be one of: id, title, author, price");
        };
        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "direction must be asc or desc");
        }
        Page<Book> books = bookService.findPage(PageRequest.of(page, size,
                Sort.by(sortDirection, entityField)), title);
        return ResponseEntity.ok(new BookPageResponse(books.getContent().stream()
                .map(BookMapper::toResponse).toList(), books.getNumber(),
                books.getSize(), books.getTotalElements(), books.getTotalPages()));
    }

    @PostMapping(value = "/books/{id}/borrow", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Borrow a copy", description = "Atomically decrements available inventory and records the borrowing.")
    public ResponseEntity<BorrowResponse> borrowBook(@PathVariable Long id) {
        BorrowResponse response = bookService.borrow(id);
        return response == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(response);
    }

    @GetMapping(
            value = "/books/{id}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Get a book", description = "Looks up one book by its identifier.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Book found", content = @Content(schema = @Schema(implementation = BookResponse.class), examples = @ExampleObject(value = "{\"id\":1,\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"isbn\":\"9780134685991\",\"price\":45.00}"))), @ApiResponse(responseCode = "404", description = "Book not found; response body is empty")})
    public ResponseEntity<BookResponse> getBookById(
            @Parameter(description = "Book identifier", example = "1") @PathVariable Long id) {

        Book book = bookService.findById(id);

        if (book == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(BookMapper.toResponse(book));
    }

    @PutMapping(
            value = "/books/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE,
                    MediaType.APPLICATION_PROBLEM_JSON_VALUE}
    )
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Replace a book", description = "Replaces all editable book fields. All request fields must be valid.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Book replaced", content = @Content(schema = @Schema(implementation = BookResponse.class))), @ApiResponse(responseCode = "400", description = "Validation or malformed-body error", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetailResponse.class))), @ApiResponse(responseCode = "404", description = "Book not found; response body is empty")})
    public ResponseEntity<BookResponse> updateBook(
            @Parameter(description = "Book identifier", example = "1") @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {

        Book updatedBook = bookService.update(id, request);

        if (updatedBook == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(BookMapper.toResponse(updatedBook));
    }

    @PatchMapping(
            value = "/books/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE,
                    MediaType.APPLICATION_PROBLEM_JSON_VALUE}
    )
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Partially update a book", description = "Updates only supplied fields. Omitted fields keep their current values; supplied values are validated.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Book updated", content = @Content(schema = @Schema(implementation = BookResponse.class))), @ApiResponse(responseCode = "400", description = "Validation or malformed-body error", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetailResponse.class))), @ApiResponse(responseCode = "404", description = "Book not found; response body is empty")})
    public ResponseEntity<BookResponse> patchBook(
            @Parameter(description = "Book identifier", example = "1") @PathVariable Long id,
            @Valid @RequestBody BookPatchRequest request) {

        Book updatedBook = bookService.patch(id, request);

        if (updatedBook == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(BookMapper.toResponse(updatedBook));
    }

    @DeleteMapping("/books/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a book", description = "Permanently removes a book from the catalog. Its author remains in the author registry.")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Book deleted"), @ApiResponse(responseCode = "404", description = "Book not found; response body is empty")})
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {

        boolean deleted = bookService.delete(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping(
            value = "/authors",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "List authors", description = "Returns the authors represented in the current book catalog as JSON or XML.")
    @ApiResponse(responseCode = "200", description = "Authors returned", content = @Content(array = @ArraySchema(schema = @Schema(implementation = AuthorResponse.class)), examples = @ExampleObject(value = "[{\"id\":1,\"name\":\"Joshua Bloch\"}]")))
    public ResponseEntity<List<AuthorResponse>> getAuthors() {
        return ResponseEntity.ok(bookService.findAllAuthors());
    }
    @GetMapping(
            value = "/authors/{authorId}/books",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "List books by author", description = "Returns books associated with an author ID; an empty result is represented as 404 by the existing API.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Books returned", content = @Content(array = @ArraySchema(schema = @Schema(implementation = BookResponse.class)))), @ApiResponse(responseCode = "404", description = "No books found for this author; response body is empty")})
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(
            @Parameter(description = "Author identifier", example = "1") @PathVariable Long authorId) {

        List<Book> books = bookService.findBooksByAuthorId(authorId);

        if (books.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<BookResponse> response = books.stream()
                .map(BookMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }
}
