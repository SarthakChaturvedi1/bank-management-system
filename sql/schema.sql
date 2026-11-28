CREATE DATABASE IF NOT EXISTS jdbc_bank_demo CHARACTER SET utf8mb4;
USE jdbc_bank_demo;

CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    holder_name VARCHAR(100) NOT NULL,
    account_type VARCHAR(10) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL,
    CONSTRAINT valid_account_type CHECK (account_type IN ('SAVINGS', 'CURRENT')),
    CONSTRAINT nonnegative_balance CHECK (balance >= 0)
);
