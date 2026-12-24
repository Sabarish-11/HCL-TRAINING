package com.hcltraining.booksapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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

    // Keep this legacy display column for the Day 32 API and author search.
    @Column(name = "author", nullable = false, length = 120)
    private String authorName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AuthorEntity author;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "isbn", nullable = false, columnDefinition = "TEXT")
    private String isbn;

    @Column(name = "price", nullable = false)
    private double price;

    @Column(name = "available_copies", nullable = false)
    private int availableCopies = 5;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @OneToMany(mappedBy = "book")
    private List<BorrowingEntity> borrowings = new ArrayList<>();

    protected BookEntity() {
    }

    public BookEntity(String title, String authorName, String isbn, double price) {
        this.title = title;
        this.authorName = authorName;
        this.isbn = isbn;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthorName() {
        return authorName;
    }

    public AuthorEntity getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public double getPrice() {
        return price;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public Long getVersion() {
        return version;
    }

    public List<BorrowingEntity> getBorrowings() {
        return List.copyOf(borrowings);
    }

    public void setAuthor(AuthorEntity newAuthor) {
        Objects.requireNonNull(newAuthor, "A book must have an author");
        if (author == newAuthor) {
            return;
        }
        if (author != null) {
            author.removeBookReference(this);
        }
        author = newAuthor;
        if (newAuthor != null) {
            newAuthor.addBookReference(this);
        }
    }

    public void replace(String title, String authorName, AuthorEntity author,
                        String isbn, double price) {
        this.title = title;
        this.authorName = authorName;
        setAuthor(author);
        this.isbn = isbn;
        this.price = price;
    }

    public void borrowOneCopy() {
        if (availableCopies < 1) {
            throw new IllegalStateException("No copies are currently available");
        }
        availableCopies--;
    }
}
