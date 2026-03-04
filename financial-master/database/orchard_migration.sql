/*
 乡村果园采摘记账系统 - 数据库迁移脚本
 Date: 2026-02-24
*/

USE `financial`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 用户表改造 (x_user)
-- ----------------------------
-- 检查字段是否存在，如果不存在则添加（使用存储过程或直接尝试添加，这里直接添加，如果已存在会报错但可忽略）
-- ALTER TABLE `x_user` ADD COLUMN `frozen` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否冻结 0-否 1-是';
-- ALTER TABLE `x_user` ADD COLUMN `nickname` VARCHAR(50) NULL COMMENT '昵称';
-- ALTER TABLE `x_user` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间';

-- ----------------------------
-- 2. 表重命名与改造 (billin -> income, billout -> expense)
-- ----------------------------
RENAME TABLE `billin` TO `income`;
ALTER TABLE `income` MODIFY COLUMN `theme` VARCHAR(255) COMMENT '收入项目';
ALTER TABLE `income` ADD COLUMN `order_id` BIGINT NULL COMMENT '关联订单ID';
ALTER TABLE `income` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

RENAME TABLE `billout` TO `expense`;
ALTER TABLE `expense` MODIFY COLUMN `theme` VARCHAR(255) COMMENT '支出项目';
ALTER TABLE `expense` ADD COLUMN `category` VARCHAR(50) COMMENT '支出类别：人工/物料/运输/其他';
ALTER TABLE `expense` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';

-- ----------------------------
-- 3. 深度改造表 (notice -> activity)
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(255) NOT NULL COMMENT '活动标题',
  `content` text COMMENT '活动内容',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '类型 1-公告 2-采摘活动 3-限时优惠',
  `start_time` datetime COMMENT '开始时间',
  `end_time` datetime COMMENT '结束时间',
  `discount_rate` decimal(3,2) COMMENT '折扣率',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 0-下架 1-上架',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动公告表';

-- ----------------------------
-- 4. 深度改造表 (goal -> fruit)
-- ----------------------------
DROP TABLE IF EXISTS `goal`;
CREATE TABLE `fruit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) NOT NULL COMMENT '水果名称',
  `variety` varchar(100) COMMENT '品种',
  `price` decimal(10,2) NOT NULL COMMENT '采摘单价（元/斤）',
  `stock` int NOT NULL DEFAULT 0 COMMENT '可采摘库存（斤）',
  `unit` varchar(20) DEFAULT '斤' COMMENT '计量单位',
  `season` varchar(50) COMMENT '采摘季节',
  `description` text COMMENT '描述',
  `image_url` varchar(500) COMMENT '图片地址',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 0-下架 1-上架',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水果配置表';

-- ----------------------------
-- 5. 深度改造表 (note -> comment)
-- ----------------------------
DROP TABLE IF EXISTS `note`;
CREATE TABLE `comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int NOT NULL COMMENT '用户ID',
  `order_id` bigint COMMENT '关联订单ID',
  `content` text NOT NULL COMMENT '评价内容',
  `rating` tinyint NOT NULL DEFAULT 5 COMMENT '评分 1-5',
  `images` varchar(2000) COMMENT '评价图片（JSON数组）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态 0-待审核 1-已通过 2-已拒绝',
  `reply` text COMMENT '商家回复',
  `reply_time` datetime COMMENT '回复时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ----------------------------
-- 6. 深度改造表 (card -> coupon)
-- ----------------------------
DROP TABLE IF EXISTS `card`;
CREATE TABLE `coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) NOT NULL COMMENT '优惠券名称',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '类型 1-满减券 2-折扣券 3-免费券',
  `amount` decimal(10,2) COMMENT '优惠金额（满减券）',
  `discount` decimal(3,2) COMMENT '折扣率（折扣券）',
  `min_order_amount` decimal(10,2) DEFAULT 0.00 COMMENT '最低订单金额',
  `total_count` int NOT NULL DEFAULT 0 COMMENT '发放总量',
  `used_count` int NOT NULL DEFAULT 0 COMMENT '已使用数量',
  `start_time` datetime NOT NULL COMMENT '生效开始时间',
  `end_time` datetime NOT NULL COMMENT '生效结束时间',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 0-停用 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- ----------------------------
-- 7. 新增表 (user_coupon)
-- ----------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int NOT NULL COMMENT '用户ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态 0-未使用 1-已使用 2-已过期',
  `use_time` datetime COMMENT '使用时间',
  `order_id` bigint COMMENT '使用的订单ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ----------------------------
-- 8. 新增表 (orchard)
-- ----------------------------
DROP TABLE IF EXISTS `orchard`;
CREATE TABLE `orchard` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) NOT NULL COMMENT '果园名称',
  `address` varchar(500) COMMENT '详细地址',
  `longitude` decimal(10,6) COMMENT '经度',
  `latitude` decimal(10,6) COMMENT '纬度',
  `phone` varchar(20) COMMENT '联系电话',
  `open_time` varchar(50) COMMENT '营业时间',
  `description` text COMMENT '果园介绍',
  `images` varchar(2000) COMMENT '果园图片（JSON数组）',
  `traffic_guide` text COMMENT '交通指南',
  `notice` text COMMENT '温馨提示',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 0-休园 1-营业',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='果园信息表';

-- ----------------------------
-- 9. 新增表 (schedule)
-- ----------------------------
DROP TABLE IF EXISTS `schedule`;
CREATE TABLE `schedule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `date` date NOT NULL COMMENT '日期',
  `max_capacity` int NOT NULL DEFAULT 100 COMMENT '最大接待人数',
  `booked_count` int NOT NULL DEFAULT 0 COMMENT '已预约人数',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 0-不可预约 1-可预约',
  `remark` varchar(255) COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date` (`date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约配置表';

-- ----------------------------
-- 10. 新增表 (picking_order)
-- ----------------------------
DROP TABLE IF EXISTS `picking_order`;
CREATE TABLE `picking_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` varchar(32) NOT NULL COMMENT '订单编号',
  `user_id` int NOT NULL COMMENT '用户ID',
  `picking_date` date NOT NULL COMMENT '采摘日期',
  `persons` int NOT NULL DEFAULT 1 COMMENT '采摘人数',
  `contact_name` varchar(50) NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) NOT NULL COMMENT '联系电话',
  `total_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  `paid_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
  `coupon_id` bigint COMMENT '使用的优惠券ID',
  `discount_amount` decimal(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态 0-待支付 1-已支付待确认 2-已确认 3-服务完成 4-已取消 5-退款中 6-已退款',
  `pay_time` datetime COMMENT '支付时间',
  `pay_method` varchar(20) COMMENT '支付方式',
  `transaction_id` varchar(64) COMMENT '支付流水号',
  `confirm_time` datetime COMMENT '确认时间',
  `complete_time` datetime COMMENT '完成时间',
  `cancel_time` datetime COMMENT '取消时间',
  `cancel_reason` varchar(255) COMMENT '取消原因',
  `refund_time` datetime COMMENT '退款时间',
  `refund_reason` varchar(255) COMMENT '退款原因',
  `refund_amount` decimal(10,2) COMMENT '退款金额',
  `remark` varchar(500) COMMENT '订单备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '删除标识',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_picking_date` (`picking_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采摘订单表';

-- ----------------------------
-- 11. 新增表 (order_item)
-- ----------------------------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `fruit_id` bigint NOT NULL COMMENT '水果ID',
  `fruit_name` varchar(100) NOT NULL COMMENT '水果名称',
  `unit_price` decimal(10,2) NOT NULL COMMENT '单价',
  `quantity` decimal(10,2) NOT NULL COMMENT '数量（斤）',
  `amount` decimal(10,2) NOT NULL COMMENT '小计金额',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ----------------------------
-- 12. 菜单数据初始化
-- ----------------------------
TRUNCATE TABLE `x_menu`;
TRUNCATE TABLE `x_role_menu`;

-- 插入菜单
INSERT INTO `x_menu` (`menu_id`, `component`, `path`, `redirect`, `name`, `title`, `icon`, `parent_id`, `is_leaf`, `hidden`) VALUES 
(1, NULL, '/dashboard', NULL, 'Dashboard', '首页看板', 'el-icon-data-analysis', 0, 'Y', 0),
(2, 'orchard/Index', '/orchard', NULL, 'Orchard', '果园管理', 'el-icon-grape', 0, 'Y', 0),
(3, 'fruit/Index', '/fruit', NULL, 'Fruit', '水果配置', 'el-icon-apple', 0, 'Y', 0),
(4, 'schedule/Index', '/schedule', NULL, 'Schedule', '预约配置', 'el-icon-calendar', 0, 'Y', 0),
(5, 'order/Index', '/order', NULL, 'Order', '订单管理', 'el-icon-tickets', 0, 'Y', 0),
(6, NULL, '/finance', NULL, 'Finance', '财务管理', 'el-icon-money', 0, 'N', 0),
(7, 'finance/Income', '/income', NULL, 'Income', '收入记录', 'el-icon-top', 6, 'Y', 0),
(8, 'finance/Expense', '/expense', NULL, 'Expense', '支出记录', 'el-icon-bottom', 6, 'Y', 0),
(9, 'activity/Index', '/activity', NULL, 'Activity', '活动公告', 'el-icon-bell', 0, 'Y', 0),
(10, 'comment/Index', '/comment', NULL, 'Comment', '评价管理', 'el-icon-chat-dot-round', 0, 'Y', 0),
(11, 'coupon/Index', '/coupon', NULL, 'Coupon', '优惠券管理', 'el-icon-discount', 0, 'Y', 0),
(12, 'user/Index', '/user', NULL, 'User', '用户监控', 'el-icon-user', 0, 'Y', 0),
(13, 'report/Index', '/report', NULL, 'Report', '报表分析', 'el-icon-document', 0, 'Y', 0),
(14, NULL, '/system', NULL, 'System', '系统设置', 'el-icon-setting', 0, 'N', 0),
(15, 'system/role/Index', '/role', NULL, 'Role', '角色管理', 'el-icon-s-custom', 14, 'Y', 0),
(16, 'system/menu/Index', '/menu', NULL, 'Menu', '菜单管理', 'el-icon-menu', 14, 'Y', 0);

-- 插入管理员角色菜单关联（拥有所有权限）
INSERT INTO `x_role_menu` (`role_id`, `menu_id`) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), 
(1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16);

-- ----------------------------
-- 13. 初始化示例数据
-- ----------------------------
-- 果园信息
INSERT INTO `orchard` (`name`, `address`, `phone`, `open_time`, `description`, `status`) VALUES 
('阳光生态果园', '浙江省杭州市临安区太湖源镇', '0571-88888888', '08:00-18:00', '阳光生态果园占地500亩，拥有草莓、樱桃、葡萄、水蜜桃等多种优质水果采摘区，是集休闲观光、采摘体验、科普教育为一体的现代农业示范园。', 1);

-- 水果配置
INSERT INTO `fruit` (`name`, `variety`, `price`, `stock`, `unit`, `season`, `description`, `status`) VALUES 
('红颜草莓', '红颜', 35.00, 500, '斤', '12月-4月', '个大味甜，口感极佳', 1),
('大樱桃', '美早', 60.00, 300, '斤', '5月-6月', '色泽红艳，肉厚核小', 1),
('巨峰葡萄', '巨峰', 15.00, 1000, '斤', '8月-10月', '果粒大，汁多味甜', 1);

-- 活动公告
INSERT INTO `activity` (`title`, `content`, `type`, `start_time`, `end_time`, `discount_rate`, `status`) VALUES 
('春季采摘节开幕啦', '欢迎大家来参加春季采摘节，草莓畅吃！', 2, '2026-03-01 00:00:00', '2026-04-30 23:59:59', 1.00, 1),
('周末特惠活动', '本周末所有水果采摘8.8折优惠', 3, '2026-03-07 00:00:00', '2026-03-08 23:59:59', 0.88, 1);

-- 优惠券
INSERT INTO `coupon` (`name`, `type`, `amount`, `min_order_amount`, `total_count`, `start_time`, `end_time`, `status`) VALUES 
('新用户专享券', 1, 10.00, 50.00, 1000, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
('满200减30', 1, 30.00, 200.00, 500, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1);

SET FOREIGN_KEY_CHECKS = 1;
