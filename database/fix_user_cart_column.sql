-- Chạy một lần trên database đã được tạo bằng phiên bản script cũ.
USE `bingchun_23`;

-- Bỏ khóa ngoại hiện tại trước khi đổi tên cột được tham chiếu.
ALTER TABLE `detailCart` DROP FOREIGN KEY `fk_detail_cart_cart`;
ALTER TABLE `user_cart`
  CHANGE COLUMN `cartId` `cart_id` BIGINT NOT NULL AUTO_INCREMENT;
ALTER TABLE `detailCart`
  ADD CONSTRAINT `fk_detail_cart_cart`
  FOREIGN KEY (`cart_id`) REFERENCES `user_cart` (`cart_id`);
