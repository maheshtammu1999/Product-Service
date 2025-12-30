-- Database setup script for Product Management API

-- Create database
CREATE DATABASE IF NOT EXISTS productdb;
USE productdb;

-- Create user (optional, modify credentials as needed)
-- CREATE USER 'productuser'@'localhost' IDENTIFIED BY 'productpass';
-- GRANT ALL PRIVILEGES ON productdb.* TO 'productuser'@'localhost';
-- FLUSH PRIVILEGES;

-- Sample data insertion (optional)
-- The application will auto-create tables via Hibernate DDL

-- Insert sample products after application startup
-- INSERT INTO products (name, price, quantity, category, deleted, created_at, updated_at) VALUES
-- ('Laptop', 999.99, 10, 'Electronics', false, NOW(), NOW()),
-- ('Mouse', 29.99, 50, 'Electronics', false, NOW(), NOW()),
-- ('Keyboard', 79.99, 25, 'Electronics', false, NOW(), NOW()),
-- ('Monitor', 299.99, 15, 'Electronics', false, NOW(), NOW()),
-- ('Desk Chair', 199.99, 8, 'Furniture', false, NOW(), NOW());