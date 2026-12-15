-- Thêm 10 sản phẩm mẫu và ảnh tương ứng.
-- Giả sử ảnh được đặt tên tstc1.png ... tstc10.png trên cùng URL.
USE `bingchun_23`;

START TRANSACTION;

INSERT INTO `products`
  (`productName`, `price`, `quantity`, `description`, `isActive`, `created_at`, `rating`, `category_id`)
VALUES
  ('Trà sữa trân châu đường đen', 45000, 100, 'Trà sữa đậm vị với trân châu đường đen.', b'1', NOW(), 5, NULL),
  ('Trà sữa matcha', 49000, 100, 'Matcha thơm dịu kết hợp cùng sữa tươi.', b'1', NOW(), 5, NULL),
  ('Trà đào cam sả', 42000, 100, 'Trà đào thanh mát, cam tươi và sả thơm.', b'1', NOW(), 5, NULL),
  ('Trà vải', 42000, 100, 'Trà trái cây vị vải ngọt dịu.', b'1', NOW(), 5, NULL),
  ('Cà phê sữa đá', 35000, 100, 'Cà phê rang xay pha cùng sữa đặc.', b'1', NOW(), 5, NULL),
  ('Bạc xỉu', 39000, 100, 'Cà phê sữa nhiều sữa, vị nhẹ nhàng.', b'1', NOW(), 5, NULL),
  ('Cacao kem cheese', 49000, 100, 'Cacao thơm đắng nhẹ phủ kem cheese béo mặn.', b'1', NOW(), 5, NULL),
  ('Sữa tươi trân châu đường đen', 49000, 100, 'Sữa tươi kết hợp trân châu đường đen.', b'1', NOW(), 5, NULL),
  ('Trà chanh mật ong', 35000, 100, 'Trà chanh tươi pha mật ong.', b'1', NOW(), 5, NULL),
  ('Trà dâu', 42000, 100, 'Trà trái cây vị dâu chua ngọt.', b'1', NOW(), 5, NULL);

INSERT INTO `product_image` (`product_id`, `imageUrl`, `isMain`, `createdAt`)
SELECT p.`product_id`, CONCAT('https://polyester-pie-discipline-viewing.trycloudflare.com/tstc', v.n, '.png'), b'1', NOW()
FROM `products` p
JOIN (
  SELECT 'Trà sữa trân châu đường đen' AS product_name, 1 AS n UNION ALL
  SELECT 'Trà sữa matcha', 2 UNION ALL
  SELECT 'Trà đào cam sả', 3 UNION ALL
  SELECT 'Trà vải', 4 UNION ALL
  SELECT 'Cà phê sữa đá', 5 UNION ALL
  SELECT 'Bạc xỉu', 6 UNION ALL
  SELECT 'Cacao kem cheese', 7 UNION ALL
  SELECT 'Sữa tươi trân châu đường đen', 8 UNION ALL
  SELECT 'Trà chanh mật ong', 9 UNION ALL
  SELECT 'Trà dâu', 10
) v ON p.`productName` = v.product_name;

COMMIT;
