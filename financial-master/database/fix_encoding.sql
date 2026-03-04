-- 修复乱码数据脚本
-- 请在 MySQL 客户端工具（如 Navicat、DBeaver）中执行此脚本
-- 确保连接时使用 UTF-8 编码

USE `financial`;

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

-- 验证修复结果
SELECT * FROM `orchard`;
SELECT * FROM `fruit`;
SELECT * FROM `activity`;
SELECT * FROM `coupon`;
