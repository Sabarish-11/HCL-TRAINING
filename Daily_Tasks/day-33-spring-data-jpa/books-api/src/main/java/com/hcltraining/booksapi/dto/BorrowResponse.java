package com.hcltraining.booksapi.dto;

import java.time.LocalDateTime;

public record BorrowResponse(
        Long bookId,
        int availableCopies,
        Long borrowingId,
        LocalDateTime borrowedAt
) {
}
