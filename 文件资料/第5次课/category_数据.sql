-- 第5次课：完善category表结构 + 插入示例分类数据
-- 在 vueshop 库执行

-- 1. 给 category 表加两个字段
ALTER TABLE `category`
  ADD COLUMN `icon` varchar(255) DEFAULT NULL COMMENT '分类图标' AFTER `sort_order`,
  ADD COLUMN `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用' AFTER `icon`;

-- 2. 插入一级分类（10个）
INSERT INTO `category` (`category_name`, `parent_id`, `sort_order`, `icon`) VALUES
('手机数码', 0, 1, 'phone'),
('电脑办公', 0, 2, 'computer'),
('家用电器', 0, 3, 'appliance'),
('服装鞋帽', 0, 4, 'clothes'),
('食品生鲜', 0, 5, 'food'),
('美妆护肤', 0, 6, 'cosmetic'),
('母婴玩具', 0, 7, 'baby'),
('运动户外', 0, 8, 'sports'),
('汽车用品', 0, 9, 'car'),
('图书音像', 0, 10, 'book');

-- 3. 插入二级分类（手机数码 parent_id=1 下6个）
INSERT INTO `category` (`category_name`, `parent_id`, `sort_order`) VALUES
('手机', 1, 1),
('平板电脑', 1, 2),
('耳机', 1, 3),
('相机', 1, 4),
('智能设备', 1, 5),
('手机配件', 1, 6);

-- 4. 插入二级分类（电脑办公 parent_id=2 下6个）
INSERT INTO `category` (`category_name`, `parent_id`, `sort_order`) VALUES
('笔记本', 2, 1),
('台式机', 2, 2),
('显示器', 2, 3),
('办公设备', 2, 4),
('网络产品', 2, 5),
('电脑配件', 2, 6);
