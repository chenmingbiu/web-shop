-- ============================================================
-- web-shop 数据库建表脚本
-- 目标：MySQL 8.x（InnoDB / utf8mb4）
-- 用法：mysql -u root -p < schema.sql
-- 说明：脚本可重复执行（按外键依赖逆序先 DROP 再 CREATE）
-- ============================================================

CREATE DATABASE IF NOT EXISTS web_shop
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE web_shop;

DROP TABLE IF EXISTS remember_tokens;
DROP TABLE IF EXISTS email_logs;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- ------------------------------------------------------------
-- 1. 用户表（顾客与管理员共用，role 区分）
-- ------------------------------------------------------------
CREATE TABLE users (
    id            BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username      VARCHAR(50)         NOT NULL                COMMENT '登录名，唯一',
    email         VARCHAR(120)        NOT NULL                COMMENT '邮箱，唯一',
    password_hash VARCHAR(100)        NOT NULL                COMMENT 'BCrypt 哈希，不存明文',
    role          ENUM('customer','admin') NOT NULL DEFAULT 'customer' COMMENT '角色',
    is_active     TINYINT(1)          NOT NULL DEFAULT 1      COMMENT '1 正常 / 0 停用',
    created_at    DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户';

-- ------------------------------------------------------------
-- 2. 商品分类表
-- ------------------------------------------------------------
CREATE TABLE categories (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name       VARCHAR(50)     NOT NULL                COMMENT '分类名称',
    sort_order INT             NOT NULL DEFAULT 0      COMMENT '排序号（小在前）',
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类';

-- ------------------------------------------------------------
-- 3. 商品表
-- ------------------------------------------------------------
CREATE TABLE products (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    category_id BIGINT UNSIGNED NOT NULL                COMMENT '所属分类',
    name        VARCHAR(120)    NOT NULL                COMMENT '商品名称',
    description TEXT                                    COMMENT '商品描述',
    price       DECIMAL(10,2)   NOT NULL                COMMENT '单价（元）',
    stock       INT             NOT NULL DEFAULT 0      COMMENT '库存',
    image_url   VARCHAR(255)    DEFAULT NULL            COMMENT '图片相对路径',
    status      ENUM('on_sale','off_sale') NOT NULL DEFAULT 'on_sale' COMMENT '上架/下架',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_products_category (category_id),
    KEY idx_products_name (name),
    KEY idx_products_status (status),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品';

-- ------------------------------------------------------------
-- 4. 收货地址表
-- ------------------------------------------------------------
CREATE TABLE addresses (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    user_id    BIGINT UNSIGNED NOT NULL                COMMENT '所属用户',
    receiver   VARCHAR(50)     NOT NULL                COMMENT '收货人',
    phone      VARCHAR(30)     NOT NULL                COMMENT '联系电话',
    province   VARCHAR(50)     NOT NULL                COMMENT '省',
    city       VARCHAR(50)     NOT NULL                COMMENT '市',
    detail     VARCHAR(200)    NOT NULL                COMMENT '详细地址',
    is_default TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '是否默认地址',
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_addresses_user (user_id),
    CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址';

-- ------------------------------------------------------------
-- 5. 购物车表（同一用户同一商品只占一行，数量累加）
-- ------------------------------------------------------------
CREATE TABLE cart_items (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
    user_id    BIGINT UNSIGNED NOT NULL                COMMENT '所属用户',
    product_id BIGINT UNSIGNED NOT NULL                COMMENT '商品',
    quantity   INT             NOT NULL DEFAULT 1      COMMENT '数量',
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_cart_user_product (user_id, product_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车';

-- ------------------------------------------------------------
-- 6. 订单表（收货信息为下单时快照，之后改地址不影响历史订单）
-- ------------------------------------------------------------
CREATE TABLE orders (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no     VARCHAR(32)     NOT NULL                COMMENT '订单号，唯一（业务编号）',
    user_id      BIGINT UNSIGNED NOT NULL                COMMENT '下单用户',
    status       ENUM('pending_payment','paid','shipped','completed','cancelled')
                                 NOT NULL DEFAULT 'pending_payment' COMMENT '订单状态',
    total_amount DECIMAL(10,2)   NOT NULL                COMMENT '订单总额',
    receiver     VARCHAR(50)     NOT NULL                COMMENT '收货人（快照）',
    phone        VARCHAR(30)     NOT NULL                COMMENT '联系电话（快照）',
    address      VARCHAR(300)    NOT NULL                COMMENT '收货地址（快照）',
    created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    paid_at      DATETIME        DEFAULT NULL            COMMENT '付款时间',
    shipped_at   DATETIME        DEFAULT NULL            COMMENT '发货时间',
    completed_at DATETIME        DEFAULT NULL            COMMENT '完成时间',
    cancelled_at DATETIME        DEFAULT NULL            COMMENT '取消时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_order_no (order_no),
    KEY idx_orders_user (user_id),
    KEY idx_orders_status (status),
    KEY idx_orders_created (created_at),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单';

-- ------------------------------------------------------------
-- 7. 订单明细表（商品名称、单价为下单时快照）
--    注：product_id 不设外键——商品被删除后历史订单仍应保留快照
-- ------------------------------------------------------------
CREATE TABLE order_items (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    order_id     BIGINT UNSIGNED NOT NULL                COMMENT '所属订单',
    product_id   BIGINT UNSIGNED NOT NULL                COMMENT '商品ID（快照引用）',
    product_name VARCHAR(120)    NOT NULL                COMMENT '商品名称（快照）',
    unit_price   DECIMAL(10,2)   NOT NULL                COMMENT '成交单价（快照）',
    quantity     INT             NOT NULL                COMMENT '购买数量',
    subtotal     DECIMAL(10,2)   NOT NULL                COMMENT '小计 = unit_price * quantity',
    PRIMARY KEY (id),
    KEY idx_order_items_order (order_id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细';

-- ------------------------------------------------------------
-- 8. 支付流水表（模拟支付网关写入，每单至多一条成功流水）
-- ------------------------------------------------------------
CREATE TABLE payments (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '流水ID',
    order_id   BIGINT UNSIGNED NOT NULL                COMMENT '订单',
    payment_no VARCHAR(40)     NOT NULL                COMMENT '支付流水号，唯一',
    method     VARCHAR(20)     NOT NULL DEFAULT 'mock' COMMENT '支付方式',
    amount     DECIMAL(10,2)   NOT NULL                COMMENT '支付金额',
    status     ENUM('success','failed') NOT NULL DEFAULT 'success' COMMENT '支付结果',
    paid_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '支付时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_payments_payment_no (payment_no),
    KEY idx_payments_order (order_id),
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付流水';

-- ------------------------------------------------------------
-- 9. 邮件发送台账（记录每封通知邮件的发送结果，失败可重发）
-- ------------------------------------------------------------
CREATE TABLE email_logs (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    order_id   BIGINT UNSIGNED DEFAULT NULL            COMMENT '关联订单',
    type       VARCHAR(30)     NOT NULL                COMMENT '邮件类型：order_confirm / ship_notify',
    recipient  VARCHAR(120)    NOT NULL                COMMENT '收件人邮箱',
    subject    VARCHAR(200)    NOT NULL                COMMENT '邮件主题',
    status     ENUM('pending','sent','failed') NOT NULL DEFAULT 'pending' COMMENT '发送状态',
    error_msg  VARCHAR(500)    DEFAULT NULL            COMMENT '失败原因',
    retries    INT             NOT NULL DEFAULT 0      COMMENT '重试次数',
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    sent_at    DATETIME        DEFAULT NULL            COMMENT '发送成功时间',
    PRIMARY KEY (id),
    KEY idx_email_logs_order (order_id),
    KEY idx_email_logs_status (status),
    CONSTRAINT fk_email_logs_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='邮件发送台账';

-- ------------------------------------------------------------
-- 10. “记住我”令牌表（Cookie 自动登录）
--     Cookie 明文 = selector:token；库中只存 token 的 SHA-256 摘要
-- ------------------------------------------------------------
CREATE TABLE remember_tokens (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '令牌ID',
    user_id    BIGINT UNSIGNED NOT NULL                COMMENT '所属用户',
    selector   VARCHAR(32)     NOT NULL                COMMENT '选择器（Cookie 前半段）',
    token_hash CHAR(64)        NOT NULL                COMMENT '令牌 SHA-256 摘要（不存明文）',
    expires_at DATETIME        NOT NULL                COMMENT '过期时间',
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_remember_selector (selector),
    KEY idx_remember_user (user_id),
    CONSTRAINT fk_remember_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='记住我令牌';
