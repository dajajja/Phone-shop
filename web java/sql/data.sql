-- ============================================================
-- 初始化数据：分类 + 商品（用户请通过 POST /user/register 注册）
-- ============================================================
USE `vueshop`;

-- 顶级分类
INSERT INTO `category` (`category_id`, `category_name`, `parent_id`, `sort_order`) VALUES
  (1, 'Xplay', 0, 1),
  (2, 'X系列', 0, 2),
  (3, 'Y系列', 0, 3),
  (4, '充电器', 0, 4),
  (5, '保护膜', 0, 5),
  (6, '耳机音响', 0, 6),
  (7, '智能外设', 0, 7);

-- 子分类
INSERT INTO `category` (`category_id`, `category_name`, `parent_id`, `sort_order`) VALUES
  (8,  'Xplay6', 1, 1),
  (9,  'X9Plus', 2, 1),
  (10, 'X20Plus', 2, 2),
  (11, 'Y69', 3, 1),
  (12, 'Y55', 3, 2),
  (13, 'Y66', 3, 3),
  (14, '闪充充电器', 4, 1),
  (15, '原装数据线', 4, 2),
  (16, '原装钢化膜', 5, 1),
  (17, '高清保护膜', 5, 2),
  (18, '原装音乐耳机', 6, 1),
  (19, '乐心手环', 7, 1);

-- 商品
INSERT INTO `product` (`product_name`, `description`, `price`, `stock`, `category_id`, `status`) VALUES
  ('X18 青春版', '潮流镜面渐变色', 1100.00, 100, 2, 1),
  ('X20Plus 全面屏', 'X20A 18:9高清全面屏', 1500.00, 100, 2, 1),
  ('Y69 全面屏手机', '前置2400万像素', 2500.00, 100, 3, 1),
  ('Xplay6 128G版', '后置双摄,镭射镌刻', 1800.00, 100, 1, 1),
  ('闪充充电器', '原装闪充充电头', 99.00, 200, 4, 1),
  ('原装数据线', 'Type-C 原装数据线', 29.00, 500, 4, 1),
  ('原装钢化膜', '高透防刮钢化膜', 49.00, 300, 5, 1),
  ('原装音乐耳机', 'XE680 线控耳机', 129.00, 150, 6, 1),
  ('乐心手环', '心率监测智能手环', 199.00, 80, 7, 1);

-- 收货地址（下单测试用，需先注册用户 laixihong；也可改为自己的 user_id）
INSERT INTO `address` (`user_id`, `recipient_name`, `phone`, `detail_address`, `is_default`)
SELECT `user_id`, '赖锡鸿', `phone`, '广东省广州市天河区某某路1号', 1
FROM `user` WHERE `username` = 'laixihong';
