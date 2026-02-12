-- 创建数据库
CREATE DATABASE IF NOT EXISTS spring_cloud_demo;
USE spring_cloud_demo;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 商品表
CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    category VARCHAR(100),
    image_url VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_number VARCHAR(50) UNIQUE NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_order_number (order_number)
);

-- 订单项表
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
);

-- 支付记录表
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    transaction_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id)
);

-- 商品库存表 (用于Seata分布式事务演示)
CREATE TABLE IF NOT EXISTS product_stock (
    product_id BIGINT PRIMARY KEY,
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    version INTEGER DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Seata需要的undo_log表
CREATE TABLE IF NOT EXISTS undo_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id BIGINT NOT NULL,
    xid VARCHAR(100) NOT NULL,
    context VARCHAR(128) NOT NULL,
    rollback_info LONGBLOB NOT NULL,
    log_status INT NOT NULL,
    log_created DATETIME NOT NULL,
    log_modified DATETIME NOT NULL,
    UNIQUE KEY ux_undo_log (xid, branch_id)
);

-- 插入测试数据
-- 用户数据
INSERT INTO users (username, email, password, first_name, last_name, phone) VALUES
('admin', 'admin@example.com', '$2a$10$7JB720yubVSOfvK5j6s0oOjGHOOzn2oLs1yAtuMGjYp8KMQW7VS2G', 'Admin', 'User', '13800138000'),
('user1', 'user1@example.com', '$2a$10$7JB720yubVSOfvK5j6s0oOjGHOOzn2oLs1yAtuMGjYp8KMQW7VS2G', 'Test', 'User1', '13800138001'),
('user2', 'user2@example.com', '$2a$10$7JB720yubVSOfvK5j6s0oOjGHOOzn2oLs1yAtuMGjYp8KMQW7VS2G', 'Test', 'User2', '13800138002');

-- 商品数据
INSERT INTO products (name, description, price, stock_quantity, category, image_url) VALUES
('iPhone 15 Pro', '最新款苹果手机，搭载A17芯片', 7999.00, 100, '手机', 'https://example.com/iphone15.jpg'),
('MacBook Air M3', '轻薄笔记本电脑，搭载M3芯片', 8999.00, 50, '笔记本', 'https://example.com/macbook.jpg'),
('AirPods Pro 2', '主动降噪无线耳机', 1899.00, 200, '耳机', 'https://example.com/airpods.jpg'),
('iPad Air', '10.9英寸平板电脑，搭载M1芯片', 4799.00, 80, '平板', 'https://example.com/ipad.jpg'),
('Apple Watch Series 9', '智能手表，健康监测', 3199.00, 150, '穿戴设备', 'https://example.com/watch.jpg');

-- 商品库存数据
INSERT INTO product_stock (product_id, stock_quantity) VALUES
(1, 100),
(2, 50),
(3, 200),
(4, 80),
(5, 150);