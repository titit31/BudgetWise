-- ==============================================================================
-- BudgetWise Increment 1 Database Schema Reference
-- This script creates the database and the users table for BudgetWise.
-- Note: Spring Data JPA automatically verifies and updates this table on startup,
-- but this script can be executed manually in MySQL Workbench or mysql CLI.
-- ==============================================================================

CREATE DATABASE IF NOT EXISTS budgetwise_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE budgetwise_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_STUDENT',
    auth_provider VARCHAR(30) NOT NULL DEFAULT 'LOCAL',
    provider_id VARCHAR(100) NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    reset_token_hash VARCHAR(64) NULL UNIQUE,
    reset_token_expires_at DATETIME NULL,
    reset_requested_at DATETIME NULL,
    credential_revision VARCHAR(36) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_email (email),
    INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Increment 3 tables: owner-scoped financial data (Hibernate manages schema at startup).
CREATE TABLE IF NOT EXISTS categories (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(60) NOT NULL,
 default_category BOOLEAN NOT NULL, CONSTRAINT uq_category_owner_name UNIQUE(user_id,name),
 FOREIGN KEY(user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS financial_transactions (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, category_id BIGINT NOT NULL,
 type VARCHAR(10) NOT NULL, amount DECIMAL(14,2) NOT NULL, transaction_date DATE NOT NULL,
 description VARCHAR(250) NOT NULL, original_amount DECIMAL(14,2), original_currency VARCHAR(3),
 exchange_rate DECIMAL(20,10), rate_updated_at TIMESTAMP NULL, request_id VARCHAR(36),
 CONSTRAINT chk_finance_positive CHECK (amount > 0),
 CONSTRAINT uq_finance_request UNIQUE(user_id,request_id), INDEX idx_finance_owner_date(user_id,transaction_date),
 FOREIGN KEY(user_id) REFERENCES users(id), FOREIGN KEY(category_id) REFERENCES categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS budgets (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, period VARCHAR(10) NOT NULL,
 start_date DATE NOT NULL, end_date DATE NOT NULL, limit_amount DECIMAL(14,2) NOT NULL,
 dismissed_level INT NOT NULL DEFAULT 0, CONSTRAINT chk_budget_positive CHECK (limit_amount > 0), CONSTRAINT uq_budget_period UNIQUE(user_id,period,start_date),
 INDEX idx_budget_owner_date(user_id,start_date), FOREIGN KEY(user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
