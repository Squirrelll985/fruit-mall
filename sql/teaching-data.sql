USE fruit_mall_demo;
SET NAMES utf8mb4;

-- A disabled, synthetic catalogue owner. It cannot log into the app.
INSERT INTO t_user (id, username, password, salt, role, status)
VALUES (1, 'demo_catalogue_owner', REPEAT('0', 64), 'disabled', 'MERCHANT', 0);
INSERT INTO t_shop (id, merchant_id, shop_name, intro)
VALUES (1, 1, '教学果铺', '用来练习下单的示范店铺');
INSERT INTO t_category (id, name, sort_no) VALUES (1, '时令水果', 10), (2, '热带水果', 20);
INSERT INTO t_product (id, shop_id, category_id, name, price, unit, stock, description, cover_image) VALUES
(1, 1, 1, '示例苹果', 12.80, '盒', 20, '测试购物车数量与订单金额', '/img/default-fruit.png'),
(2, 1, 2, '示例芒果', 18.50, '盒', 8, '测试库存变更与分类筛选', '/img/default-fruit.png');
