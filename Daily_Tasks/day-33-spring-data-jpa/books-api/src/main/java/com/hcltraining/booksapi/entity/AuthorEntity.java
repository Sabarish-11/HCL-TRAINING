package com.hcltraining.booksapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;

@Entity
@Table(name = "authors")
public class AuthorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "author_id")
    private Long id;

    @Column(name = "name", nullable = false, length = 120, unique = true)
    private String name;

    @OneToMany(mappedBy = "author", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<BookEntity> books = new ArrayList<>();

    protected AuthorEntity() {
    }

    public AuthorEntity(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<BookEntity> getBooks() {
        return List.copyOf(books);
    }

    public void addBook(BookEntity book) {
        if (book == null) {
            throw new IllegalArgumentException("Book is required");
        }
        if (book.getAuthor() != this) {
            book.setAuthor(this);
        } else {
            addBookReference(book);
        }
    }

    public void removeBook(BookEntity book) {
        if (book != null && book.getAuthor() == this) {
            throw new IllegalStateException(
                    "A book must keep an author; reassign it instead of removing it.");
        }
    }

    void addBookReference(BookEntity book) {
        if (!books.contains(book)) {
            books.add(book);
        }
    }

    void removeBookReference(BookEntity book) {
        books.remove(book);
    }

    public void forgetDeletedBook(BookEntity book) {
        removeBookReference(book);
    }
}
