package com.hcltraining.booksapi.repository;

import com.hcltraining.booksapi.entity.BorrowingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowingRepository extends JpaRepository<BorrowingEntity, Long> {
    long countByBook_Id(Long bookId);
    boolean existsByBook_Id(Long bookId);
}
