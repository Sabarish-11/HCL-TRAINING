package com.hcltraining.booksapi;

import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.entity.BorrowingEntity;
import com.hcltraining.booksapi.exception.BookUnavailableException;
import com.hcltraining.booksapi.repository.BookRepository;
import com.hcltraining.booksapi.repository.BorrowingRepository;
import com.hcltraining.booksapi.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BooksBorrowingTests {
    @Autowired private BookService bookService;
    @Autowired private BookRepository bookRepository;
    @Autowired private MockMvc mockMvc;
    @MockitoSpyBean private BorrowingRepository borrowingRepository;

    @Test
    void borrowingDecrementsInventoryAndPersistsBorrowing() {
        long bookId = createBook();
        var response = bookService.borrow(bookId);
        var saved = bookRepository.findById(bookId).orElseThrow();
        assertThat(response.availableCopies()).isEqualTo(4);
        assertThat(saved.getAvailableCopies()).isEqualTo(4);
        assertThat(saved.getVersion()).isEqualTo(1L);
        assertThat(borrowingRepository.countByBook_Id(bookId)).isEqualTo(1);
    }

    @Test
    void normalBookUpdatePreservesInventory() {
        long bookId = createBook();
        bookService.borrow(bookId);
        String suffix = UUID.randomUUID().toString();
        bookService.update(bookId, new BookRequest("Updated " + suffix,
                "Updated author " + suffix, "9780134685991", 16.00));
        assertThat(bookRepository.findById(bookId).orElseThrow().getAvailableCopies())
                .isEqualTo(4);
    }

    @Test
    void borrowEndpointReturnsUpdatedStockAndMeaningfulNoCopyConflict() throws Exception {
        long bookId = createBook();
        mockMvc.perform(post("/api/books/{id}/borrow", bookId).with(TestAuth.user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(4));
        for (int i = 0; i < 4; i++) {
            bookService.borrow(bookId);
        }
        mockMvc.perform(post("/api/books/{id}/borrow", bookId).with(TestAuth.user()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("No copies available"))
                .andExpect(jsonPath("$.detail").value(
                        "No copies of this book are currently available."));
    }

    @Test
    void deletingBookWithBorrowingHistoryReturnsConflictAndPreservesBothRows()
            throws Exception {
        long bookId = createBook();
        bookService.borrow(bookId);

        mockMvc.perform(delete("/api/books/{id}", bookId).with(TestAuth.admin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Book has borrowing history"))
                .andExpect(jsonPath("$.detail").value(
                        "A book with borrowing history cannot be deleted."));

        assertThat(bookRepository.findById(bookId)).isPresent();
        assertThat(borrowingRepository.countByBook_Id(bookId)).isEqualTo(1);
    }

    @Test
    void borrowingFailsWhenNoCopiesRemain() {
        long bookId = createBook();
        for (int i = 0; i < 5; i++) {
            bookService.borrow(bookId);
        }
        assertThatThrownBy(() -> bookService.borrow(bookId))
                .isInstanceOf(BookUnavailableException.class)
                .hasMessageContaining("No copies");
        assertThat(bookRepository.findById(bookId).orElseThrow().getAvailableCopies())
                .isZero();
        assertThat(borrowingRepository.countByBook_Id(bookId)).isEqualTo(5);
    }

    @Test
    void borrowingLedgerFailureRollsBackInventoryAndVersion() {
        long bookId = createBook();
        doThrow(new DataIntegrityViolationException("simulated ledger write failure"))
                .when(borrowingRepository).saveAndFlush(any(BorrowingEntity.class));
        assertThatThrownBy(() -> bookService.borrow(bookId))
                .isInstanceOf(DataIntegrityViolationException.class);
        var saved = bookRepository.findById(bookId).orElseThrow();
        assertThat(saved.getAvailableCopies()).isEqualTo(5);
        assertThat(saved.getVersion()).isZero();
        assertThat(borrowingRepository.countByBook_Id(bookId)).isZero();
    }

    private long createBook() {
        String suffix = UUID.randomUUID().toString();
        return bookService.create(new BookRequest("Borrow " + suffix,
                "Borrower Author " + suffix, "9780134685991", 15.00)).id();
    }
}
