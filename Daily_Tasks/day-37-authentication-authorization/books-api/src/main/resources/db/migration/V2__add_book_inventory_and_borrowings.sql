ALTER TABLE books
    ADD COLUMN available_copies INT NOT NULL DEFAULT 5,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE book_borrowings (
    borrow_id BIGINT NOT NULL AUTO_INCREMENT,
    book_id BIGINT NOT NULL,
    borrowed_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_book_borrowings PRIMARY KEY (borrow_id),
    INDEX idx_book_borrowings_book_id (book_id),
    CONSTRAINT fk_book_borrowings_book FOREIGN KEY (book_id)
        REFERENCES books (book_id)
) ENGINE=InnoDB;
