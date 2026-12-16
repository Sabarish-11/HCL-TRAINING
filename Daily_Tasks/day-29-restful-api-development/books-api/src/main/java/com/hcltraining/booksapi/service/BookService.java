package com.hcltraining.booksapi.service;

import com.hcltraining.booksapi.dto.BookMapper;
import com.hcltraining.booksapi.dto.AuthorResponse;
import com.hcltraining.booksapi.dto.BookPatchRequest;
import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.model.Book;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookService {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final Map<String, Long> authorIds = new ConcurrentHashMap<>();
    private final Map<Long, String> authors = new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(1);
    private final AtomicLong authorIdGenerator = new AtomicLong(1);

    public Book create(BookRequest request) {
        Long id = idGenerator.getAndIncrement();
        registerAuthor(request.author());

        Book book = BookMapper.toBook(request, id);
        books.put(id, book);
        return book;
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public List<Book> searchByTitle(String title) {
        return books.values().stream()
                .filter(book -> book.title()
                        .toLowerCase()
                        .contains(title.toLowerCase()))
                .toList();
    }

    public Book findById(Long id) {
        return books.get(id);
    }

    public Book update(Long id, BookRequest request) {
        if (!books.containsKey(id)) {
            return null;
        }

        registerAuthor(request.author());

        Book updatedBook = BookMapper.toBook(request, id);
        books.put(id, updatedBook);
        return updatedBook;
    }

    public Book patch(Long id, BookPatchRequest request) {
        Book existing = books.get(id);

        if (existing == null) {
            return null;
        }

        String title = request.title() != null
                ? request.title() : existing.title();

        String author = request.author() != null
                ? request.author() : existing.author();

        String isbn = request.isbn() != null
                ? request.isbn() : existing.isbn();

        double price = request.price() != null
                ? request.price() : existing.price();

        registerAuthor(author);

        Book updatedBook = new Book(
                id, title, author, isbn, price
        );

        books.put(id, updatedBook);
        return updatedBook;
    }


    public List<AuthorResponse> findAllAuthors() {
        return authors.entrySet().stream()
                .map(entry -> new AuthorResponse(entry.getKey(), entry.getValue()))
                .sorted(java.util.Comparator.comparing(AuthorResponse::id))
                .toList();
    }
    public List<Book> findBooksByAuthorId(Long authorId) {
        String authorName = authors.get(authorId);

        if (authorName == null) {
            return List.of();
        }

        return books.values().stream()
                .filter(book -> authorName.equals(book.author()))
                .toList();
    }

    private void registerAuthor(String authorName) {
        if (authorName == null || authorName.isBlank()) {
            return;
        }

        authorIds.computeIfAbsent(authorName, name -> {
            Long id = authorIdGenerator.getAndIncrement();
            authors.put(id, name);
            return id;
        });
    }

    public boolean delete(Long id) {
        return books.remove(id) != null;
    }
}
