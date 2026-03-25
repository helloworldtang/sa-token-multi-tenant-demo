-- 创建数据库
CREATE DATABASE IF NOT EXISTS sa_tenant_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sa_tenant_demo;

-- 租户表
CREATE TABLE IF NOT EXISTS tenant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用'
);

-- 用户表（绑定租户）
CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    role VARCHAR(20) NOT NULL COMMENT '角色：admin, user, finance'
);

-- 订单表（绑定租户）
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL COMMENT '租户户ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单号',
    amount DECIMAL(10, 2) NOT NULL COMMENT '金额',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待支付，1-已支付，2-已取消'
);

-- 插入测试数据
INSERT INTO tenant (id, name, status) VALUES
(100, '测试租户A', 1),
(200, '测试租户B', 1);

-- 插入用户（租户A）
INSERT INTO user (id, tenant_id, username, password, role) VALUES
(1, 100, 'admin_a', '123456', 'admin'),
(2, 100, 'finance_a', '123456', 'finance'),
(3, 100, 'user_a', '123456', 'user');

-- 插入用户（租户B）
INSERT INTO user (id, tenant_id, username, password, role) VALUES
(4, 200, 'admin_b', '123456', 'admin'),
(5, 200, 'finance_b', '123456', 'finance'),
(6, 200, 'user_b', '123456', 'user');

-- 插入订单（租户A）
INSERT INTO orders (tenant_id, order_no, amount, status) VALUES
(100, 'ORD10001', 100.00, 1),
(100, 'ORD10002', 200.00, 0),
(100, 'ORD10003', 300.00, 1);

-- 插入订单（租户B）
INSERT INTO orders (tenant_id, order_no, amount, status) VALUES
(200, 'ORD20001', 150.00, 1),
(200, 'ORD20002', 250.00, 0);
