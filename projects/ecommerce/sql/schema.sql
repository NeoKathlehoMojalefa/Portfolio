-- ============================================================
-- E-Commerce REST API — MySQL Schema
-- Run: mysql -u root -p < schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

CREATE TABLE users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       ENUM('USER','ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE products (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(200) NOT NULL,
    description TEXT,
    price       DECIMAL(10,2) NOT NULL,
    stock       INT NOT NULL DEFAULT 0,
    category    VARCHAR(100),
    image_url   VARCHAR(500),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE cart_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY uq_cart (user_id, product_id)
);

CREATE TABLE orders (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT NOT NULL,
    total_amount     DECIMAL(10,2) NOT NULL,
    status           ENUM('PENDING','CONFIRMED','SHIPPED','DELIVERED','CANCELLED') DEFAULT 'PENDING',
    shipping_address VARCHAR(500),
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE order_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id   BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id)   REFERENCES orders(id)   ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
);

-- ============================================================
-- Seed Data
-- ============================================================
-- Passwords: BCrypt — admin123 and user123
INSERT INTO users (name, email, password, role) VALUES
('Admin User', 'admin@shop.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'ADMIN'),
('John Doe',   'user@shop.com',  '$2a$10$8K1p/a0dR6xxC/zNzKxGIeOlQBJkFmb3IazL8XqV0Q0AeHjGgVaRi', 'USER');

INSERT INTO products (name, description, price, stock, category, image_url) VALUES
('Wireless Headphones',   'Premium noise-cancelling headphones with 30h battery.',  1665.00, 50,  'Electronics', 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400'),
('Mechanical Keyboard',   'TKL keyboard with RGB and blue switches.',               2405.00, 30,  'Electronics', 'https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400'),
('Laptop Stand',          'Adjustable aluminium stand for all laptops.',             832.00, 80,  'Accessories', 'https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400'),
('USB-C Hub',             '7-in-1 USB-C hub with HDMI and PD charging.',            740.00, 120, 'Accessories', 'https://images.unsplash.com/photo-1625895197185-efcec01cffe0?w=400'),
('Running Shoes',         'Lightweight cushioned shoes for everyday training.',     1388.00, 60,  'Footwear',    'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400'),
('Backpack',              '30L waterproof backpack with laptop compartment.',       1110.00, 45,  'Bags',        'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400'),
('Smart Watch',           'Fitness tracker with heart rate monitor and GPS.',       3700.00, 25,  'Electronics', 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400'),
('Desk Lamp',             'LED lamp with adjustable colour temperature.',            648.00, 100, 'Home',        'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=400');
