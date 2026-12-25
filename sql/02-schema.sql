-- ============================================================
-- Online Shopping Microservices - Database Schema (MySQL 8.x)
-- ============================================================
-- Each microservice owns its own isolated database.
-- No cross-database foreign keys are used so every service
-- remains independently deployable.

-- 1. Product Service Database (productdb)
CREATE DATABASE IF NOT EXISTS productdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE productdb;

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    price DOUBLE NOT NULL CHECK (price > 0),
    quantity INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    category VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. User Service Database (userdb)
CREATE DATABASE IF NOT EXISTS userdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE userdb;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(300),
    role VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 3. Order Service Database (orderdb)
CREATE DATABASE IF NOT EXISTS orderdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE orderdb;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(150),
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DOUBLE NOT NULL CHECK (unit_price > 0),
    total_amount DOUBLE NOT NULL CHECK (total_amount > 0),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    payment_id BIGINT,
    payment_status VARCHAR(30),
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 4. Payment Service Database (paymentdb)
-- Note: Payments are simulated for academic purposes only.
-- Never store real credit/debit card numbers or CVV values.
CREATE DATABASE IF NOT EXISTS paymentdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE paymentdb;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    amount DOUBLE NOT NULL CHECK (amount > 0),
    payment_method VARCHAR(40) NOT NULL,
    transaction_reference VARCHAR(64) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL,
    message VARCHAR(255),
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
