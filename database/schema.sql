CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_holder VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    balance DECIMAL(12,2) DEFAULT 0.00,
    account_type VARCHAR(20),
    created_date DATE
);

CREATE TABLE IF NOT EXISTS transactions (
    txn_id INT PRIMARY KEY AUTO_INCREMENT,
    account_id INT,
    txn_type VARCHAR(10),
    amount DECIMAL(12,2),
    txn_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(200),
    CONSTRAINT fk_transactions_account
      FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);
