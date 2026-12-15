-- Khởi tạo cấu trúc database cho ứng dụng BEbingchun_23.
-- Chạy file này trong MySQL Workbench hoặc: mysql -u <user> -p < database/bingchun_23.sql
-- Script tạo bảng; dữ liệu đã mất cần được khôi phục từ backup riêng.

CREATE DATABASE IF NOT EXISTS `bingchun_23`
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `bingchun_23`;

CREATE TABLE IF NOT EXISTS `roles` (
  `role_id` INT NOT NULL,
  `role_name` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`role_id`), UNIQUE KEY `uk_roles_role_name` (`role_name`)
) ENGINE=InnoDB;

INSERT IGNORE INTO `roles` (`role_id`, `role_name`) VALUES
  (0, 'USER'), (1, 'ADMIN'), (2, 'MANAGER');

CREATE TABLE IF NOT EXISTS `accounts` (
  `account_id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255), `image` VARCHAR(255),
  `createAt` DATETIME(6), `point` INT,
  `isActive` BIT(1), `isUpdateProfile` BIT(1),
  `role_id` INT,
  PRIMARY KEY (`account_id`), UNIQUE KEY `uk_accounts_username` (`username`),
  KEY `idx_accounts_role` (`role_id`),
  CONSTRAINT `fk_accounts_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `categories` (
  `category_id` BIGINT NOT NULL AUTO_INCREMENT, `categoryName` VARCHAR(100) NOT NULL,
  `description` TEXT, `isActive` BIT(1), PRIMARY KEY (`category_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `products` (
  `product_id` BIGINT NOT NULL AUTO_INCREMENT, `productName` VARCHAR(150) NOT NULL,
  `price` INT, `quantity` INT NOT NULL, `description` VARCHAR(255), `isActive` BIT(1),
  `created_at` DATETIME(6), `rating` INT, `category_id` BIGINT,
  PRIMARY KEY (`product_id`), KEY `idx_products_category` (`category_id`),
  CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `promotions` (
  `promotion_id` BIGINT NOT NULL AUTO_INCREMENT, `code` VARCHAR(50),
  `discountPercent` INT, `startDate` DATE, `endDate` DATE, `isActive` BIT(1),
  `quantity` INT NOT NULL, `minOrderAmount` INT NOT NULL, `applyToAll` BIT(1) NOT NULL,
  PRIMARY KEY (`promotion_id`), UNIQUE KEY `uk_promotions_code` (`code`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `address` (
  `address_id` BIGINT NOT NULL AUTO_INCREMENT, `account_id` BIGINT,
  `name` VARCHAR(100), `phone` VARCHAR(10), `address` VARCHAR(100),
  `isDefault` BIT(1), `createdAt` DATETIME(6), PRIMARY KEY (`address_id`),
  KEY `idx_address_account` (`account_id`),
  CONSTRAINT `fk_address_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `orders` (
  `order_id` BIGINT NOT NULL AUTO_INCREMENT, `orderDate` DATETIME(6),
  `amount` DECIMAL(19,2), `status` VARCHAR(255), `orderMethod` VARCHAR(255),
  `account_id` BIGINT, `promotion_id` BIGINT, `address_id` BIGINT,
  PRIMARY KEY (`order_id`), KEY `idx_orders_account` (`account_id`),
  KEY `idx_orders_promotion` (`promotion_id`), KEY `idx_orders_address` (`address_id`),
  CONSTRAINT `fk_orders_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`),
  CONSTRAINT `fk_orders_promotion` FOREIGN KEY (`promotion_id`) REFERENCES `promotions` (`promotion_id`),
  CONSTRAINT `fk_orders_address` FOREIGN KEY (`address_id`) REFERENCES `address` (`address_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `order_details` (
  `order_detail_id` BIGINT NOT NULL AUTO_INCREMENT, `quantity` INT,
  `price` DECIMAL(19,2), `note` VARCHAR(255), `toppings` VARCHAR(255),
  `sugarLevel` VARCHAR(255), `iceLevel` VARCHAR(255), `size` VARCHAR(255),
  `order_id` BIGINT, `product_id` BIGINT, PRIMARY KEY (`order_detail_id`),
  KEY `idx_order_details_order` (`order_id`), KEY `idx_order_details_product` (`product_id`),
  CONSTRAINT `fk_order_details_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_order_details_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `product_image` (
  `image_id` BIGINT NOT NULL AUTO_INCREMENT, `product_id` BIGINT,
  `imageUrl` VARCHAR(500), `isMain` BIT(1), `createdAt` DATETIME(6),
  PRIMARY KEY (`image_id`), KEY `idx_product_image_product` (`product_id`),
  CONSTRAINT `fk_product_image_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `ingredients` (
  `ingredient_id` BIGINT NOT NULL AUTO_INCREMENT, `ingredientName` VARCHAR(100),
  `unit` VARCHAR(50), `stockQuantity` INT, `createdAt` DATETIME(6), `isActive` BIT(1),
  PRIMARY KEY (`ingredient_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `product_ingredients` (
  `pi_id` BIGINT NOT NULL AUTO_INCREMENT, `product_id` BIGINT, `ingredient_id` BIGINT,
  `quantity` INT, `unit` VARCHAR(100), PRIMARY KEY (`pi_id`),
  KEY `idx_pi_product` (`product_id`), KEY `idx_pi_ingredient` (`ingredient_id`),
  CONSTRAINT `fk_pi_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `fk_pi_ingredient` FOREIGN KEY (`ingredient_id`) REFERENCES `ingredients` (`ingredient_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `payments` (
  `payment_id` BIGINT NOT NULL AUTO_INCREMENT, `order_id` BIGINT,
  `paymentMethod` VARCHAR(50), `paymentStatus` VARCHAR(50),
  `paymentDate` DATETIME(6), `transactionId` INT, PRIMARY KEY (`payment_id`),
  KEY `idx_payments_order` (`order_id`),
  CONSTRAINT `fk_payments_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `reviews` (
  `review_id` BIGINT NOT NULL AUTO_INCREMENT, `product_id` BIGINT, `account_id` BIGINT,
  `rating` INT, `content` TEXT, `createdAt` DATETIME(6), `isActive` BIT(1), `parentId` BIGINT,
  PRIMARY KEY (`review_id`), KEY `idx_reviews_product` (`product_id`), KEY `idx_reviews_account` (`account_id`),
  CONSTRAINT `fk_reviews_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `fk_reviews_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `account_promotions` (
  `id` BIGINT NOT NULL AUTO_INCREMENT, `account_id` BIGINT NOT NULL, `promotion_id` BIGINT NOT NULL,
  `isUsed` BIT(1), `usedAt` DATETIME(6), PRIMARY KEY (`id`),
  KEY `idx_account_promotions_account` (`account_id`), KEY `idx_account_promotions_promotion` (`promotion_id`),
  CONSTRAINT `fk_account_promotions_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`),
  CONSTRAINT `fk_account_promotions_promotion` FOREIGN KEY (`promotion_id`) REFERENCES `promotions` (`promotion_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `user_cart` (
  `cart_id` BIGINT NOT NULL AUTO_INCREMENT, `account_id` BIGINT NOT NULL,
  PRIMARY KEY (`cart_id`), KEY `idx_user_cart_account` (`account_id`),
  CONSTRAINT `fk_user_cart_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `detailCart` (
  `id` BIGINT NOT NULL AUTO_INCREMENT, `quantity` INT, `product_id` BIGINT, `cart_id` BIGINT,
  PRIMARY KEY (`id`), KEY `idx_detail_cart_product` (`product_id`), KEY `idx_detail_cart_cart` (`cart_id`),
  CONSTRAINT `fk_detail_cart_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `fk_detail_cart_cart` FOREIGN KEY (`cart_id`) REFERENCES `user_cart` (`cart_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `notification` (
  `notification_id` BIGINT NOT NULL AUTO_INCREMENT, `account_id` BIGINT,
  `title` VARCHAR(100), `content` VARCHAR(500), `isRead` BIT(1), `createdAt` DATETIME(6),
  PRIMARY KEY (`notification_id`), KEY `idx_notification_account` (`account_id`),
  CONSTRAINT `fk_notification_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `order_status_history` (
  `historyId` BIGINT NOT NULL AUTO_INCREMENT, `order_id` BIGINT, `status` VARCHAR(50),
  `changedAt` DATETIME(6), `changed_by` BIGINT, PRIMARY KEY (`historyId`),
  KEY `idx_order_history_order` (`order_id`), KEY `idx_order_history_account` (`changed_by`),
  CONSTRAINT `fk_order_history_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_order_history_account` FOREIGN KEY (`changed_by`) REFERENCES `accounts` (`account_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `banner` (
  `bannerId` BIGINT NOT NULL AUTO_INCREMENT, `bannerName` VARCHAR(200), `bannerImage` VARCHAR(200),
  `bannerSite` VARCHAR(200), `description` VARCHAR(200), `isActive` BIT(1), `priority` TINYINT,
  `createAt` DATETIME(6), `updateAt` DATETIME(6), PRIMARY KEY (`bannerId`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `audit_logs` (
  `log_id` BIGINT NOT NULL AUTO_INCREMENT, `account_id` BIGINT, `action` VARCHAR(255),
  `createdAt` DATETIME(6), PRIMARY KEY (`log_id`), KEY `idx_audit_logs_account` (`account_id`),
  CONSTRAINT `fk_audit_logs_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `contact` (
  `contactId` BIGINT NOT NULL AUTO_INCREMENT, `phone` VARCHAR(10), `email` VARCHAR(100),
  `name` VARCHAR(100), `updateAt` DATETIME(6), `createAt` DATETIME(6), `isActive` BIT(1),
  PRIMARY KEY (`contactId`)
) ENGINE=InnoDB;
