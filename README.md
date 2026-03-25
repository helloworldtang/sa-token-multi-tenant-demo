# Sa-Token 多租户 SaaS 系统数据隔离示例

## 项目介绍

这是一个基于 Sa-Token + MyBatis 的多租户 SaaS 系统数据隔离示例项目。

演示如何通过三层隔离（认证层、授权层、数据层）实现多租户数据安全隔离。

## 核心特性

1. **认证层**：Sa-Token 登录时绑定租户信息
2. **授权层**：Sa-Token 注解检查角色和权限
3. **数据层**：MyBatis 拦截器自动添加 tenant_id 条件

## 项目结构

```
sa-token-multi-tenant-demo/
├── controller/          # 控制层
│   ├── AuthController.java      # 登录认证
│   └── OrderController.java     # 订单管理
├── service/             # 业务层
│   ├── AuthService.java
│   └── OrderService.java
├── mapper/              # 数据访问层
│   ├── UserMapper.java
│   └── OrderMapper.java
├── interceptor/         # 拦截器
│   ├── TenantInterceptor.java    # 租户拦截器
│   └── AuthInterceptor.java      # 认证拦截器
├── entity/              # 实体类
│   ├── User.java
│   └── Order.java
├── config/              # 配置类
│   └── SaTokenConfig.java
└── application.yml      # 配置文件
```

## 数据库表设计

```sql
-- 租户表
CREATE TABLE tenant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    status TINYINT DEFAULT 1
);

-- 用户表（绑定租户）
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL  -- admin, user, finance
);

-- 订单表（绑定租户）
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    order_no VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status TINYINT DEFAULT 0
);
```

## 使用方法

1. 创建数据库并执行 SQL 脚本
2. 修改 `application.yml` 中的数据库配置
3. 运行项目
4. 测试接口（见 README 测试部分）

## 避坑指南

1. **漏加 tenant_id**：使用 MyBatis 拦截器自动添加
2. **session 过期**：使用 `getSession(false)` 避免空指针
3. **跨租户访问**：永远从 session 获取 tenant_id，不要信任前端传参
4. **批量操作**：先查询再操作，确保只处理当前租户数据

## 相关文章

[面试官问我：多租户SaaS系统怎么用sa-token做数据隔离？我答错了一半](https://mp.weixin.qq.com/s/xxx)
