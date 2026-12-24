package com.hcltraining.booksapi;

import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.entity.BookEntity;
import com.hcltraining.booksapi.repository.BookRepository;
import com.hcltraining.booksapi.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class BookOptimisticLockTests {
    @Autowired private BookService bookService;
    @Autowired private BookRepository bookRepository;
    @Autowired private PlatformTransactionManager transactionManager;

    @Test
    void staleDetachedBookUpdateRaisesOptimisticLockConflict() {
        String suffix = UUID.randomUUID().toString();
        long id = bookService.create(new BookRequest("Lock " + suffix,
                "Lock Author " + suffix, "9780134685991", 10)).id();
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        BookEntity first = tx.execute(status -> bookRepository.findById(id).orElseThrow());
        BookEntity stale = tx.execute(status -> bookRepository.findById(id).orElseThrow());

        tx.executeWithoutResult(status -> {
            first.borrowOneCopy();
            bookRepository.saveAndFlush(first);
        });
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            stale.borrowOneCopy();
            bookRepository.saveAndFlush(stale);
        })).isInstanceOf(OptimisticLockingFailureException.class);

        BookEntity finalBook = bookRepository.findById(id).orElseThrow();
        assertThat(finalBook.getAvailableCopies()).isEqualTo(4);
        assertThat(finalBook.getVersion()).isEqualTo(1L);
        bookService.delete(id);
    }
}
