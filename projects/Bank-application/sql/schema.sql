-- =====================================================================
--  Bank Application Database Schema (MySQL 8.0+)
--  VUT Diploma in IT (Software Development) - Java/JDBC Project
-- =====================================================================
--  Run this once before starting the Java application:
--      mysql -u root -p < schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

-- ---------------------------------------------------------------------
-- accounts: one row per bank account (both Savings and Current accounts
-- live in the same table; account_type + the *_rules columns tell us
-- which subclass to rebuild in Java when we read the row back).
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS accounts (
    account_number   VARCHAR(20)     NOT NULL,
    account_holder   VARCHAR(100)    NOT NULL,
    account_type     VARCHAR(20)     NOT NULL,               -- 'SAVINGS' or 'CURRENT'
    balance          DECIMAL(15,2)   NOT NULL DEFAULT 0.00,
    interest_rate    DECIMAL(5,2)    NULL,                   -- used by SavingsAccount only
    minimum_balance  DECIMAL(15,2)   NULL,                   -- used by SavingsAccount only
    overdraft_limit  DECIMAL(15,2)   NULL,                   -- used by CurrentAccount only
    created_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (account_number),
    CONSTRAINT chk_account_type CHECK (account_type IN ('SAVINGS', 'CURRENT'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- transactions: full transaction history, one row per deposit /
-- withdrawal / transfer / interest payment. This is the persisted
-- twin of the in-memory ArrayList<Transaction> kept on each Account.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id    INT AUTO_INCREMENT PRIMARY KEY,
    account_number    VARCHAR(20)     NOT NULL,
    type              VARCHAR(20)     NOT NULL,              -- DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT, INTEREST
    amount            DECIMAL(15,2)   NOT NULL,
    balance_after     DECIMAL(15,2)   NOT NULL,
    transaction_date  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_transactions_account ON transactions(account_number);
