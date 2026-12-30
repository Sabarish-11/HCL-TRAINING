package com.hcltraining.booksapi.dto;

import com.hcltraining.booksapi.model.Book;

public class BookMapper {

    private BookMapper() {
        // Utility class
    }

    public static Book toBook(BookRequest request, Long id) {
        return new Book(
                id,
                request.title(),
                request.author(),
                request.isbn(),
                request.price()
        );
    }

    public static BookResponse toResponse(Book book) {
        return new BookResponse(
                book.id(),
                book.title(),
                book.author(),
                book.isbn(),
                book.price()
        );
    }
}