package com.hcltraining.booksapi.service;

import com.hcltraining.booksapi.dto.AuthorResponse;
import com.hcltraining.booksapi.dto.BookPatchRequest;
import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.dto.BookPageResponse;
import com.hcltraining.booksapi.dto.BorrowResponse;
import com.hcltraining.booksapi.entity.AuthorEntity;
import com.hcltraining.booksapi.entity.BookEntity;
import com.hcltraining.booksapi.model.Book;
import com.hcltraining.booksapi.repository.AuthorRepository;
import com.hcltraining.booksapi.repository.BookRepository;
import com.hcltraining.booksapi.repository.BorrowingRepository;
import com.hcltraining.booksapi.entity.BorrowingEntity;
import com.hcltraining.booksapi.exception.BookConflictException;
import com.hcltraining.booksapi.exception.BookHasBorrowingHistoryException;
import com.hcltraining.booksapi.exception.BookUnavailableException;
import java.time.LocalDateTime;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BorrowingRepository borrowingRepository;

    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository,
                       BorrowingRepository borrowingRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.borrowingRepository = borrowingRepository;
    }

    @Transactional
    public Book create(BookRequest request) {
        AuthorEntity author = registerAuthor(request.author());
        BookEntity entity = new BookEntity(request.title(), request.author(),
                request.isbn(), request.price());
        author.addBook(entity);
        entity = bookRepository.saveAndFlush(entity);
        return toBook(entity);
    }

    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return bookRepository.findAllWithAuthor(Sort.by(Sort.Direction.ASC, "id"))
                .stream().map(BookService::toBook).toList();
    }

    @Transactional(readOnly = true)
    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCaseWithAuthor(title)
                .stream().map(BookService::toBook).toList();
    }

    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return bookRepository.findWithAuthorById(id).map(BookService::toBook).orElse(null);
    }

    @Transactional
    public Book update(Long id, BookRequest request) {
        BookEntity existing = bookRepository.findWithAuthorById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        AuthorEntity author = registerAuthor(request.author());
        existing.replace(request.title(), request.author(), author,
                request.isbn(), request.price());
        return toBook(bookRepository.saveAndFlush(existing));
    }

    @Transactional
    public Book patch(Long id, BookPatchRequest request) {
        BookEntity existing = bookRepository.findWithAuthorById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        String title = request.title() != null ? request.title() : existing.getTitle();
        String authorName = request.author() != null
                ? request.author() : existing.getAuthorName();
        String isbn = request.isbn() != null ? request.isbn() : existing.getIsbn();
        double price = request.price() != null ? request.price() : existing.getPrice();
        AuthorEntity author = request.author() == null
                ? null : registerAuthor(authorName);
        existing.replace(title, authorName,
                author == null ? existing.getAuthor() : author, isbn, price);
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
        return bookRepository.findByAuthorIdWithAuthor(authorId)
                .stream().map(BookService::toBook).toList();
    }

    @Transactional(readOnly = true)
    public Page<Book> findPage(Pageable pageable, String title) {
        Page<BookEntity> page = title == null || title.isBlank()
                ? bookRepository.findAllWithAuthor(pageable)
                : bookRepository.findByTitleContainingIgnoreCaseWithAuthor(title, pageable);
        return page.map(BookService::toBook);
    }

    @Transactional
    public BorrowResponse borrow(Long id) {
        BookEntity book = bookRepository.findWithAuthorById(id).orElse(null);
        if (book == null) {
            return null;
        }
        if (book.getAvailableCopies() < 1) {
            throw new BookUnavailableException("No copies of this book are currently available.");
        }
        book.borrowOneCopy();
        try {
            bookRepository.saveAndFlush(book);
        } catch (OptimisticLockingFailureException exception) {
            throw new BookConflictException("The book inventory changed; please retry.", exception);
        }
        BorrowingEntity borrowing = borrowingRepository.saveAndFlush(
                new BorrowingEntity(book, LocalDateTime.now()));
        return new BorrowResponse(book.getId(), book.getAvailableCopies(),
                borrowing.getId(), borrowing.getBorrowedAt());
    }

    @Transactional
    public boolean delete(Long id) {
        BookEntity existing = bookRepository.findById(id).orElse(null);
        if (existing == null) {
            return false;
        }
        if (borrowingRepository.existsByBook_Id(id)) {
            throw new BookHasBorrowingHistoryException(
                    "A book with borrowing history cannot be deleted.");
        }
        if (existing.getAuthor() != null) {
            existing.getAuthor().forgetDeletedBook(existing);
        }
        bookRepository.delete(existing);
        bookRepository.flush();
        return true;
    }

    private AuthorEntity registerAuthor(String authorName) {
        return authorRepository.findByName(authorName)
                .orElseGet(() -> authorRepository.saveAndFlush(
                        new AuthorEntity(authorName)));
    }

    private static Book toBook(BookEntity entity) {
        return new Book(entity.getId(), entity.getTitle(), entity.getAuthorName(),
                entity.getIsbn(), entity.getPrice());
    }
}
