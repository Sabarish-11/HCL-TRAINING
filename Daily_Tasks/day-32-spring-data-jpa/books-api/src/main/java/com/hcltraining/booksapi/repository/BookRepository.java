package com.hcltraining.booksapi.repository;

import com.hcltraining.booksapi.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    List<BookEntity> findByTitleContainingIgnoreCase(String title);

    List<BookEntity> findByAuthorContainingIgnoreCase(String author);

    List<BookEntity> findByAuthorId(Long authorId);

    @Query("select b from BookEntity b "
            + "where lower(b.title) like lower(concat('%', :term, '%')) "
            + "or lower(b.isbn) = lower(:term)")
    List<BookEntity> searchTitleOrIsbn(@Param("term") String term);

    @Query(value = "SELECT * FROM books WHERE price >= :minimumPrice "
            + "ORDER BY book_id", nativeQuery = true)
    List<BookEntity> findAtOrAbovePrice(@Param("minimumPrice") double minimumPrice);
}
