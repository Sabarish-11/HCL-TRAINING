package com.hcltraining.booksapi.repository;

import com.hcltraining.booksapi.entity.BookEntity;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    List<BookEntity> findByTitleContainingIgnoreCase(String title);

    List<BookEntity> findByAuthorNameContainingIgnoreCase(String authorName);

    @Query("select b from BookEntity b join fetch b.author")
    List<BookEntity> findAllWithAuthor(Sort sort);

    @Query("select b from BookEntity b join fetch b.author "
            + "where lower(b.title) like lower(concat('%', :title, '%'))")
    List<BookEntity> findByTitleContainingIgnoreCaseWithAuthor(@Param("title") String title);

    @Query("select b from BookEntity b join fetch b.author")
    Page<BookEntity> findAllWithAuthor(Pageable pageable);

    @Query(value = "select b from BookEntity b join fetch b.author "
            + "where lower(b.title) like lower(concat('%', :title, '%'))",
            countQuery = "select count(b) from BookEntity b "
                    + "where lower(b.title) like lower(concat('%', :title, '%'))")
    Page<BookEntity> findByTitleContainingIgnoreCaseWithAuthor(
            @Param("title") String title, Pageable pageable);

    @Query("select b from BookEntity b join fetch b.author where b.id = :id")
    Optional<BookEntity> findWithAuthorById(@Param("id") Long id);

    @Query("select b from BookEntity b join fetch b.author where b.author.id = :authorId")
    List<BookEntity> findByAuthorIdWithAuthor(@Param("authorId") Long authorId);

    @Query("select b from BookEntity b "
            + "where lower(b.title) like lower(concat('%', :term, '%')) "
            + "or lower(b.isbn) = lower(:term)")
    List<BookEntity> searchTitleOrIsbn(@Param("term") String term);

    @Query(value = "SELECT * FROM books WHERE price >= :minimumPrice "
            + "ORDER BY book_id", nativeQuery = true)
    List<BookEntity> findAtOrAbovePrice(@Param("minimumPrice") double minimumPrice);
}
