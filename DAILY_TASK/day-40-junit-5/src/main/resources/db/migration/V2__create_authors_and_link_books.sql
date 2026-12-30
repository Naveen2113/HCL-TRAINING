-- Day 33: Normalize authors table, add inventory & optimistic locking, create borrow_records
-- Compatible with MySQL 8+ and H2 (MODE=MySQL).

CREATE TABLE authors (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    bio VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_authors PRIMARY KEY (id)
);

-- Add normalized FK, copy tracking, and @Version column to books
ALTER TABLE books ADD COLUMN author_id BIGINT;
ALTER TABLE books ADD COLUMN total_copies INT NOT NULL DEFAULT 3;
ALTER TABLE books ADD COLUMN available_copies INT NOT NULL DEFAULT 3;
ALTER TABLE books ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Migrate any existing rows in books (safe if table is empty)
INSERT INTO authors (name)
SELECT DISTINCT author_name FROM books WHERE author_name IS NOT NULL;

UPDATE books b
SET author_id = (
    SELECT a.id FROM authors a WHERE a.name = b.author_name LIMIT 1
)
WHERE b.author_id IS NULL;

ALTER TABLE books MODIFY author_id BIGINT NOT NULL;
ALTER TABLE books DROP COLUMN author_name;
ALTER TABLE books ADD CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors (id);
CREATE INDEX idx_books_author_id ON books (author_id);

-- Transactional borrowing history table
CREATE TABLE borrow_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    book_id BIGINT NOT NULL,
    borrower_name VARCHAR(120) NOT NULL,
    borrowed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    returned_at TIMESTAMP NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT pk_borrow_records PRIMARY KEY (id),
    CONSTRAINT fk_borrow_records_book FOREIGN KEY (book_id) REFERENCES books (id)
);

CREATE INDEX idx_borrow_records_book_id ON borrow_records (book_id);
