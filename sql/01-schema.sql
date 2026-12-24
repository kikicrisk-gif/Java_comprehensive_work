-- MySQL 8.4，单用户。只创建缺失的库表，不重置已有记录。
CREATE DATABASE IF NOT EXISTS account_book_demo CHARACTER SET utf8mb4;
USE account_book_demo;

CREATE TABLE IF NOT EXISTS account_book (
    book_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    book_name VARCHAR(100) NOT NULL,
    initial_capital DECIMAL(15,2) NOT NULL,
    next_entry_id INT NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CHECK (CHAR_LENGTH(TRIM(book_name)) > 0),
    CHECK (initial_capital >= 0),
    CHECK (next_entry_id > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS book_entry (
    book_id INT NOT NULL,
    entry_id INT NOT NULL,
    category VARCHAR(100) NOT NULL,
    entry_type VARCHAR(7) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    note VARCHAR(255) NOT NULL DEFAULT '',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (book_id, entry_id),
    CONSTRAINT fk_entry_book FOREIGN KEY (book_id) REFERENCES account_book(book_id)
        ON DELETE RESTRICT,
    CHECK (entry_id > 0),
    CHECK (CHAR_LENGTH(TRIM(category)) > 0),
    CHECK (entry_type IN ('INCOME','EXPENSE')),
    CHECK (amount > 0),
    INDEX idx_book_time (book_id, created_at)
) ENGINE=InnoDB;
