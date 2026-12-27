-- ============================================================
-- MS DAIRY - MySQL Database Schema
-- Database: ms_dairy_db
-- ============================================================

CREATE DATABASE IF NOT EXISTS ms_dairy_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ms_dairy_db;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS delivery_addresses;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS payment_settings;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- roles
-- ------------------------------------------------------------
CREATE TABLE roles (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(30) NOT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_roles_name UNIQUE (name)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- users
-- ------------------------------------------------------------
CREATE TABLE users (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name          VARCHAR(120) NOT NULL,
  email              VARCHAR(150) NOT NULL,
  phone              VARCHAR(20)  NOT NULL,
  password           VARCHAR(255) NOT NULL,
  address            VARCHAR(500),
  role_id            BIGINT NOT NULL,
  blocked            TINYINT(1) NOT NULL DEFAULT 0,
  reset_token        VARCHAR(120),
  reset_token_expiry DATETIME,
  created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_users_email UNIQUE (email),
  CONSTRAINT uk_users_phone UNIQUE (phone),
  CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id),
  INDEX idx_users_role (role_id),
  INDEX idx_users_blocked (blocked)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- categories
-- ------------------------------------------------------------
CREATE TABLE categories (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  slug        VARCHAR(120) NOT NULL,
  description VARCHAR(500),
  image_url   VARCHAR(500),
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_categories_name UNIQUE (name),
  CONSTRAINT uk_categories_slug UNIQUE (slug)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- products
-- ------------------------------------------------------------
CREATE TABLE products (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  name           VARCHAR(150) NOT NULL,
  description    TEXT,
  category_id    BIGINT NOT NULL,
  quantity       VARCHAR(60)  NOT NULL,
  weight         VARCHAR(60)  NOT NULL,
  price          DECIMAL(10,2) NOT NULL,
  discount_price DECIMAL(10,2),
  stock          INT NOT NULL DEFAULT 0,
  status         VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  featured       TINYINT(1) NOT NULL DEFAULT 0,
  image_url      VARCHAR(500),
  created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id),
  CONSTRAINT chk_products_price CHECK (price >= 0),
  CONSTRAINT chk_products_stock CHECK (stock >= 0),
  INDEX idx_products_category (category_id),
  INDEX idx_products_status (status),
  INDEX idx_products_featured (featured),
  INDEX idx_products_name (name)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- carts
-- ------------------------------------------------------------
CREATE TABLE carts (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_carts_user UNIQUE (user_id),
  CONSTRAINT fk_carts_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- cart_items
-- ------------------------------------------------------------
CREATE TABLE cart_items (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  cart_id    BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity   INT NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_cart_items UNIQUE (cart_id, product_id),
  CONSTRAINT fk_cart_items_cart FOREIGN KEY (cart_id) REFERENCES carts (id) ON DELETE CASCADE,
  CONSTRAINT fk_cart_items_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
  CONSTRAINT chk_cart_items_qty CHECK (quantity > 0),
  INDEX idx_cart_items_cart (cart_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- payment_settings (single row, id = 1)
-- ------------------------------------------------------------
CREATE TABLE payment_settings (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  upi_id       VARCHAR(120),
  qr_image_url VARCHAR(500),
  instructions TEXT,
  cod_enabled  TINYINT(1) NOT NULL DEFAULT 1,
  updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- orders
-- ------------------------------------------------------------
CREATE TABLE orders (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_code       VARCHAR(40) NOT NULL,
  user_id          BIGINT NOT NULL,
  subtotal         DECIMAL(10,2) NOT NULL,
  delivery_charge  DECIMAL(10,2) NOT NULL DEFAULT 0,
  total_amount     DECIMAL(10,2) NOT NULL,
  payment_method   VARCHAR(20) NOT NULL DEFAULT 'UPI',
  payment_status   VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  order_status     VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  delivery_date    DATE,
  delivery_time    VARCHAR(40),
  delivery_address VARCHAR(600) NOT NULL,
  latitude         DECIMAL(10,7),
  longitude        DECIMAL(10,7),
  location_shared  TINYINT(1) NOT NULL DEFAULT 0,
  created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_orders_code UNIQUE (order_code),
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id),
  INDEX idx_orders_user (user_id),
  INDEX idx_orders_status (order_status),
  INDEX idx_orders_payment (payment_status),
  INDEX idx_orders_created (created_at)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- order_items
-- ------------------------------------------------------------
CREATE TABLE order_items (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id     BIGINT NOT NULL,
  product_id   BIGINT,
  product_name VARCHAR(150) NOT NULL,
  image_url    VARCHAR(500),
  price        DECIMAL(10,2) NOT NULL,
  quantity     INT NOT NULL,
  subtotal     DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
  CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE SET NULL,
  INDEX idx_order_items_order (order_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- payments
-- ------------------------------------------------------------
CREATE TABLE payments (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id        BIGINT NOT NULL,
  method          VARCHAR(20) NOT NULL DEFAULT 'UPI',
  amount          DECIMAL(10,2) NOT NULL,
  screenshot_url  VARCHAR(500),
  status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  transaction_ref VARCHAR(120),
  verified_by     BIGINT,
  verified_at     DATETIME,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
  CONSTRAINT fk_payments_verifier FOREIGN KEY (verified_by) REFERENCES users (id) ON DELETE SET NULL,
  INDEX idx_payments_order (order_id),
  INDEX idx_payments_status (status)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- delivery_addresses
-- ------------------------------------------------------------
CREATE TABLE delivery_addresses (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id      BIGINT NOT NULL,
  order_id     BIGINT,
  label        VARCHAR(60),
  address_line VARCHAR(500) NOT NULL,
  city         VARCHAR(100),
  state        VARCHAR(100),
  pincode      VARCHAR(20),
  latitude     DECIMAL(10,7),
  longitude    DECIMAL(10,7),
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_delivery_addresses_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_delivery_addresses_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
  INDEX idx_delivery_addresses_user (user_id),
  INDEX idx_delivery_addresses_order (order_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- reviews
-- ------------------------------------------------------------
CREATE TABLE reviews (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  rating     INT NOT NULL,
  comment    VARCHAR(1000),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_reviews_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
  CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
  INDEX idx_reviews_product (product_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- notifications
-- ------------------------------------------------------------
CREATE TABLE notifications (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT NOT NULL,
  title      VARCHAR(200) NOT NULL,
  message    VARCHAR(1000) NOT NULL,
  read_flag  TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  INDEX idx_notifications_user (user_id)
) ENGINE=InnoDB;
