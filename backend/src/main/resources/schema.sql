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
