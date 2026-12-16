package com.hcltraining.booksapi.controller;

import com.hcltraining.booksapi.dto.AuthorResponse;
import com.hcltraining.booksapi.dto.BookMapper;
import com.hcltraining.booksapi.dto.BookPatchRequest;
import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.dto.BookResponse;
import com.hcltraining.booksapi.model.Book;
import com.hcltraining.booksapi.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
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
    public ResponseEntity<List<BookResponse>> getBooks(
            @RequestParam(required = false) String title) {

        List<Book> books = (title == null || title.isBlank())
                ? bookService.findAll()
                : bookService.searchByTitle(title);

        List<BookResponse> response = books.stream()
                .map(BookMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping(
            value = "/books/{id}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<BookResponse> getBookById(
            @PathVariable Long id) {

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
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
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
    public ResponseEntity<BookResponse> patchBook(
            @PathVariable Long id,
            @Valid @RequestBody BookPatchRequest request) {

        Book updatedBook = bookService.patch(id, request);

        if (updatedBook == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(BookMapper.toResponse(updatedBook));
    }

    @DeleteMapping("/books/{id}")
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
    public ResponseEntity<List<AuthorResponse>> getAuthors() {
        return ResponseEntity.ok(bookService.findAllAuthors());
    }
    @GetMapping(
            value = "/authors/{authorId}/books",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(
            @PathVariable Long authorId) {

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
