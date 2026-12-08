-- ============================================================
-- 商城数据库初始化脚本
-- 数据库：vueshop
-- 说明：已修正课件原始语句中的两处问题：
--   1) order_item 外键指向 `order` 已改为 `orders`；
--   2) orders 表新增 remark 字段用于保存订单留言。
-- ============================================================

CREATE DATABASE IF NOT EXISTS `vueshop` DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE `vueshop`;

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
  `user_id`     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`    VARCHAR(50)     NOT NULL COMMENT '用户名',
  `password`    VARCHAR(100)    NOT NULL COMMENT '密码',
  `phone`       VARCHAR(20)     NOT NULL COMMENT '手机号',
  `email`       VARCHAR(100)    DEFAULT NULL COMMENT '邮箱',
  `avatar`      VARCHAR(255)    DEFAULT NULL COMMENT '头像URL',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uniq_username` (`username`),
  UNIQUE KEY `uniq_phone` (`phone`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 创建商品分类表
CREATE TABLE IF NOT EXISTS `category` (
  `category_id`   INT UNSIGNED      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` VARCHAR(50)       NOT NULL COMMENT '分类名称',
  `parent_id`     INT UNSIGNED      DEFAULT 0 COMMENT '父分类ID（0表示顶级分类）',
  `sort_order`    SMALLINT UNSIGNED DEFAULT 0 COMMENT '排序值',
  PRIMARY KEY (`category_id`),
  INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 创建商品表
CREATE TABLE IF NOT EXISTS `product` (
  `product_id`   BIGINT UNSIGNED   NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `product_name` VARCHAR(120)      NOT NULL COMMENT '商品名称',
  `description`  TEXT COMMENT '商品描述',
  `price`        DECIMAL(10,2) UNSIGNED NOT NULL COMMENT '价格',
  `stock`        INT UNSIGNED      NOT NULL DEFAULT 0 COMMENT '库存数量',
  `category_id`  INT UNSIGNED      NOT NULL COMMENT '所属分类ID',
  `status`       TINYINT UNSIGNED  NOT NULL DEFAULT 1 COMMENT '上架状态（0=下架，1=上架）',
  `create_time`  DATETIME          NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`product_id`),
  INDEX `idx_category` (`category_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_price` (`price`),
  INDEX `idx_create_time` (`create_time`),
  FULLTEXT INDEX `idx_product_name` (`product_name`),
  CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品信息表';

-- 创建购物车表
CREATE TABLE IF NOT EXISTS `cart` (
  `cart_item_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
  `user_id`      BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `product_id`   BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  `quantity`     INT UNSIGNED    NOT NULL DEFAULT 1 COMMENT '数量',
  `is_selected`  TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '是否选中（0=未选，1=选中）',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME        DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`cart_item_id`),
  UNIQUE KEY `uniq_user_product` (`user_id`, `product_id`),
  INDEX `idx_user_id` (`user_id`),
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `fk_cart_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车信息表';

-- 创建收货地址表
CREATE TABLE IF NOT EXISTS `address` (
  `address_id`     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id`        BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `recipient_name` VARCHAR(50)     NOT NULL COMMENT '收货人姓名',
  `phone`          VARCHAR(20)     NOT NULL COMMENT '联系电话',
  `detail_address` VARCHAR(255)    NOT NULL COMMENT '详细地址',
  `is_default`     TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否默认地址（0=否，1=是）',
  `create_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`address_id`),
  INDEX `idx_user_id` (`user_id`),
  CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 创建订单表
CREATE TABLE IF NOT EXISTS `orders` (
  `order_id`     BIGINT UNSIGNED   NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_sn`     VARCHAR(32)       NOT NULL COMMENT '订单号（业务唯一标识）',
  `user_id`      BIGINT UNSIGNED   NOT NULL COMMENT '用户ID',
  `address_id`   BIGINT UNSIGNED   NOT NULL COMMENT '收货地址ID',
  `total_amount` DECIMAL(10,2) UNSIGNED NOT NULL COMMENT '订单总金额',
  `status`       ENUM('PENDING_PAYMENT','PAID','SHIPPED','COMPLETED','CANCELLED')
                 NOT NULL DEFAULT 'PENDING_PAYMENT' COMMENT '订单状态',
  `remark`       VARCHAR(255)      DEFAULT NULL COMMENT '订单留言',
  `create_time`  DATETIME          NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uniq_order_sn` (`order_sn`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_create_time` (`create_time`),
  CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `fk_order_address` FOREIGN KEY (`address_id`) REFERENCES `address` (`address_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 创建订单项表
CREATE TABLE IF NOT EXISTS `order_item` (
  `order_item_id` BIGINT UNSIGNED   NOT NULL AUTO_INCREMENT COMMENT '订单项ID',
  `order_id`      BIGINT UNSIGNED   NOT NULL COMMENT '订单ID',
  `product_id`    BIGINT UNSIGNED   NOT NULL COMMENT '商品ID',
  `product_name`  VARCHAR(120)      NOT NULL COMMENT '商品快照名称',
  `product_price` DECIMAL(10,2) UNSIGNED NOT NULL COMMENT '商品快照价格',
  `quantity`      INT UNSIGNED      NOT NULL COMMENT '购买数量',
  PRIMARY KEY (`order_item_id`),
  INDEX `idx_order_id` (`order_id`),
  CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_order_item_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品明细表';
