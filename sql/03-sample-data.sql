-- ============================================================
-- Online Shopping Microservices - Sample Seed Data (MySQL 8.x)
-- ============================================================
-- Run after sql/02-schema.sql.
-- For Users, prefer registering via POST /api/users so the
-- User Service generates fresh BCrypt password hashes.

USE productdb;
INSERT INTO products (name, description, price, quantity, category) VALUES
('Laptop', 'Dell Inspiron 15 Laptop (16GB RAM, 512GB SSD)', 55000.00, 10, 'Electronics'),
('Wireless Mouse', 'Logitech Ergonomic Wireless Optical Mouse', 1200.00, 50, 'Accessories'),
('Mechanical Keyboard', 'RGB Backlit Blue Switch Mechanical Keyboard', 3500.00, 25, 'Accessories'),
('Smartphone', '5G Android Smartphone (8GB RAM, 128GB Storage)', 24999.00, 15, 'Electronics'),
('Bluetooth Headphones', 'Over-Ear Active Noise Cancelling Headphones', 4999.00, 20, 'Audio');

-- Quick verification queries
SELECT * FROM productdb.products;
