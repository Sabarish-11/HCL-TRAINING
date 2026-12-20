package com.hcltraining.booksapi.service;

import com.hcltraining.booksapi.dto.AuthorResponse;
import com.hcltraining.booksapi.dto.BookPatchRequest;
import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.entity.AuthorEntity;
import com.hcltraining.booksapi.entity.BookEntity;
import com.hcltraining.booksapi.model.Book;
import com.hcltraining.booksapi.repository.AuthorRepository;
import com.hcltraining.booksapi.repository.BookRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional
    public Book create(BookRequest request) {
        AuthorEntity author = registerAuthor(request.author());
        BookEntity entity = bookRepository.saveAndFlush(new BookEntity(
                request.title(), request.author(), author.getId(),
                request.isbn(), request.price()
        ));
        return toBook(entity);
    }

    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return bookRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream().map(BookService::toBook).toList();
    }

    @Transactional(readOnly = true)
    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title)
                .stream().map(BookService::toBook).toList();
    }

    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return bookRepository.findById(id).map(BookService::toBook).orElse(null);
    }

    @Transactional
    public Book update(Long id, BookRequest request) {
        BookEntity existing = bookRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        AuthorEntity author = registerAuthor(request.author());
        existing.replace(request.title(), request.author(), author.getId(),
                request.isbn(), request.price());
        return toBook(bookRepository.saveAndFlush(existing));
    }

    @Transactional
    public Book patch(Long id, BookPatchRequest request) {
        BookEntity existing = bookRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        String title = request.title() != null ? request.title() : existing.getTitle();
        String authorName = request.author() != null
                ? request.author() : existing.getAuthor();
        String isbn = request.isbn() != null ? request.isbn() : existing.getIsbn();
        double price = request.price() != null ? request.price() : existing.getPrice();
        AuthorEntity author = request.author() == null
                ? null : registerAuthor(authorName);
        Long authorId = author == null ? existing.getAuthorId() : author.getId();

        existing.replace(title, authorName, authorId, isbn, price);
        return toBook(bookRepository.saveAndFlush(existing));
    }

    @Transactional(readOnly = true)
    public List<AuthorResponse> findAllAuthors() {
        return authorRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(author -> new AuthorResponse(author.getId(), author.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Book> findBooksByAuthorId(Long authorId) {
        if (!authorRepository.existsById(authorId)) {
            return List.of();
        }
        return bookRepository.findByAuthorId(authorId)
                .stream().map(BookService::toBook).toList();
    }

    @Transactional
    public boolean delete(Long id) {
        BookEntity existing = bookRepository.findById(id).orElse(null);
        if (existing == null) {
            return false;
        }
        bookRepository.delete(existing);
        return true;
    }

    private AuthorEntity registerAuthor(String authorName) {
        return authorRepository.findByName(authorName)
                .orElseGet(() -> authorRepository.saveAndFlush(
                        new AuthorEntity(authorName)));
    }

    private static Book toBook(BookEntity entity) {
        return new Book(entity.getId(), entity.getTitle(), entity.getAuthor(),
                entity.getIsbn(), entity.getPrice());
    }
}
