-- ============================================================================
-- MySQL Database Setup Script for Inventory and Stock Management System
-- Database: inventory_management
-- Subject : 1BCS302 - Object Oriented Programming with Java
-- ============================================================================

CREATE DATABASE IF NOT EXISTS inventory_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE inventory_management;

-- 1. Users table (Admin authentication)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username)
) ENGINE=InnoDB;

-- 2. Suppliers table
CREATE TABLE IF NOT EXISTS suppliers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL,
    address VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_suppliers_email UNIQUE (email)
) ENGINE=InnoDB;

-- 3. Products table
CREATE TABLE IF NOT EXISTS products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description VARCHAR(500),
    purchase_price DECIMAL(12, 2) NOT NULL,
    selling_price DECIMAL(12, 2) NOT NULL,
    available_quantity INT NOT NULL,
    minimum_stock_level INT NOT NULL,
    expiry_date DATE,
    supplier_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_products_code UNIQUE (product_code),
    CONSTRAINT fk_products_supplier FOREIGN KEY (supplier_id)
        REFERENCES suppliers (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_products_purchase_price CHECK (purchase_price >= 0),
    CONSTRAINT chk_products_selling_price CHECK (selling_price >= 0),
    CONSTRAINT chk_products_quantity CHECK (available_quantity >= 0),
    CONSTRAINT chk_products_min_level CHECK (minimum_stock_level >= 0)
) ENGINE=InnoDB;

-- 4. Stock Transactions table
CREATE TABLE IF NOT EXISTS stock_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    transaction_type VARCHAR(10) NOT NULL,
    quantity INT NOT NULL,
    previous_quantity INT NOT NULL,
    resulting_quantity INT NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    remarks VARCHAR(255),
    performed_by VARCHAR(60) NOT NULL,
    transaction_date DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_transactions_product FOREIGN KEY (product_id)
        REFERENCES products (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_transactions_qty CHECK (quantity > 0)
) ENGINE=InnoDB;

-- 5. Admin notifications. Product details are snapshots so notifications remain
-- available if a referenced product is later deleted.
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    notification_key VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    product_id BIGINT,
    product_code VARCHAR(30),
    product_name VARCHAR(150),
    title VARCHAR(180) NOT NULL,
    message VARCHAR(500) NOT NULL,
    read_at DATETIME,
    resolved_at DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_notifications_key UNIQUE (notification_key),
    INDEX idx_notifications_read_created (read_at, created_at)
) ENGINE=InnoDB;
