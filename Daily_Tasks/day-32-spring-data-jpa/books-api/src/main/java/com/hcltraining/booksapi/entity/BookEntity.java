package com.hcltraining.booksapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "books")
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    // Keep the String property so Spring Data can derive the required query.
    @Column(name = "author", nullable = false, length = 120)
    private String author;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    // The author name may be searched directly; this read-only association
    // describes and validates the database relationship without duplicating
    // ownership of author_id in the entity mapping.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", insertable = false, updatable = false)
    private AuthorEntity authorEntity;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "isbn", nullable = false, columnDefinition = "TEXT")
    private String isbn;

    @Column(name = "price", nullable = false)
    private double price;

    protected BookEntity() {
    }

    public BookEntity(String title, String author, Long authorId,
                      String isbn, double price) {
        this.title = title;
        this.author = author;
        this.authorId = authorId;
        this.isbn = isbn;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public String getIsbn() {
        return isbn;
    }

    public double getPrice() {
        return price;
    }

    public void replace(String title, String author, Long authorId,
                        String isbn, double price) {
        this.title = title;
        this.author = author;
        this.authorId = authorId;
        this.isbn = isbn;
        this.price = price;
    }
}
