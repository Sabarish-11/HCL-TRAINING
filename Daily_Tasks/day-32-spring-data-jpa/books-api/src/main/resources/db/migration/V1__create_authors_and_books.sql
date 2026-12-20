CREATE TABLE authors (
    author_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
    CONSTRAINT pk_authors PRIMARY KEY (author_id),
    CONSTRAINT uq_authors_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE books (
    book_id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
    author_id BIGINT NOT NULL,
    isbn TEXT NOT NULL,
    price DOUBLE NOT NULL,
    CONSTRAINT pk_books PRIMARY KEY (book_id),
    INDEX idx_books_author_id (author_id),
    CONSTRAINT fk_books_author FOREIGN KEY (author_id)
        REFERENCES authors (author_id)
) ENGINE=InnoDB;
