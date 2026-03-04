-- 这是一个全面的字符集修复脚本
-- 旨在解决乱码问题，支持 Emoji 表情
-- 请在 MySQL 客户端工具（如 Navicat、DBeaver）中执行此脚本

-- 1. 设置数据库默认字符集
ALTER DATABASE `financial` CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

USE `financial`;

-- 2. 修改所有表的字符集为 utf8mb4
-- 系统管理表
ALTER TABLE `x_user` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `x_role` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `x_menu` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `x_user_role` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `x_role_menu` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 业务数据表
ALTER TABLE `fruit` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `orchard` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `activity` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `coupon` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `notice` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `comment` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 订单相关表
ALTER TABLE `picking_order` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `order_item` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 财务相关表
ALTER TABLE `billin` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `billout` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `card` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `goal` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 其他表
ALTER TABLE `schedule` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `note` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `user_coupon` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;


-- 3. 修复已知乱码数据 (基于原 fix_encoding.sql)
SET NAMES utf8mb4;

-- 修复果园信息
UPDATE `orchard` SET 
  `name` = '阳光生态果园',
  `address` = '浙江省杭州市临安区太湖源镇',
  `description` = '阳光生态果园占地500亩，拥有草莓、樱桃、葡萄、水蜜桃等多种优质水果采摘区，是集休闲观光、采摘体验、科普教育为一体的现代农业示范园。'
WHERE `id` = 1;

-- 修复水果数据
UPDATE `fruit` SET `name` = '红颜草莓', `variety` = '红颜', `season` = '12月-4月', `description` = '个大味甜，口感极佳' WHERE `id` = 1;
UPDATE `fruit` SET `name` = '大樱桃', `variety` = '美早', `season` = '5月-6月', `description` = '色泽红艳，肉厚核小' WHERE `id` = 2;
UPDATE `fruit` SET `name` = '巨峰葡萄', `variety` = '巨峰', `season` = '8月-10月', `description` = '果粒大，汁多味甜' WHERE `id` = 3;

-- 修复活动数据
UPDATE `activity` SET `title` = '春季采摘节开幕啦', `content` = '欢迎大家来参加春季采摘节，草莓畅吃！' WHERE `id` = 1;
UPDATE `activity` SET `title` = '周末特惠活动', `content` = '本周末所有水果采摘8.8折优惠' WHERE `id` = 2;

-- 修复优惠券数据
UPDATE `coupon` SET `name` = '新用户专享券' WHERE `id` = 1;
UPDATE `coupon` SET `name` = '满200减30' WHERE `id` = 2;

-- 4. 验证查询
SELECT 'Database Charset' as Item, @@character_set_database as Value
UNION ALL
SELECT 'Orchard Name', name FROM orchard WHERE id = 1;
