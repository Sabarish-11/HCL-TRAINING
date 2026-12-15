package com.hcltraining.booksapi.service;

import com.hcltraining.booksapi.dto.BookMapper;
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
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Book create(BookRequest request) {
        Long id = idGenerator.getAndIncrement();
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

        Book updatedBook = BookMapper.toBook(request, id);
        books.put(id, updatedBook);
        return updatedBook;
    }

    public boolean delete(Long id) {
        return books.remove(id) != null;
    }
}