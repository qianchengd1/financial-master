/*
 Navicat Premium Data Transfer

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80028
 Source Host           : localhost:3306
 Source Schema         : financial

 Target Server Type    : MySQL
 Target Server Version : 80028
 File Encoding         : 65001

 Date: 24/02/2026 14:55:00
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Database for financial system
-- ----------------------------
CREATE DATABASE IF NOT EXISTS `financial` CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci';

USE `financial`;

-- ----------------------------
-- Table structure for x_user
-- ----------------------------
DROP TABLE IF EXISTS `x_user`;
CREATE TABLE `x_user`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of x_user
-- ----------------------------
INSERT INTO `x_user` VALUES (1, 'admin', 'admin', 'admin@example.com', '13800138000', 1, NULL, 0);

-- ----------------------------
-- Table structure for x_role
-- ----------------------------
DROP TABLE IF EXISTS `x_role`;
CREATE TABLE `x_role`  (
  `role_id` int NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称',
  `role_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色描述',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of x_role
-- ----------------------------
INSERT INTO `x_role` VALUES (1, 'admin', '管理员');
INSERT INTO `x_role` VALUES (2, 'user', '普通用户');

-- ----------------------------
-- Table structure for x_user_role
-- ----------------------------
DROP TABLE IF EXISTS `x_user_role`;
CREATE TABLE `x_user_role`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '用户ID',
  `role_id` int NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_user_role_user`(`user_id` ASC) USING BTREE,
  INDEX `fk_user_role_role`(`role_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `x_role` (`role_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `x_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of x_user_role
-- ----------------------------
INSERT INTO `x_user_role` VALUES (1, 1, 1);

-- ----------------------------
-- Table structure for x_menu
-- ----------------------------
DROP TABLE IF EXISTS `x_menu`;
CREATE TABLE `x_menu`  (
  `menu_id` int NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件路径',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '路由路径',
  `redirect` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '重定向路径',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单名称',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单标题',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单图标',
  `parent_id` int NOT NULL DEFAULT 0 COMMENT '父级菜单ID',
  `is_leaf` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'Y' COMMENT '是否叶子节点 Y-是 N-否',
  `hidden` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否隐藏 0-不隐藏 1-隐藏',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of x_menu
-- ----------------------------
INSERT INTO `x_menu` VALUES (1, NULL, '/system', NULL, 'System', '系统管理', 'el-icon-setting', 0, 'N', 0);
INSERT INTO `x_menu` VALUES (2, 'user/Index', '/user', NULL, 'User', '用户管理', 'el-icon-user', 1, 'Y', 0);
INSERT INTO `x_menu` VALUES (3, NULL, '/finance', NULL, 'Finance', '财务管理', 'el-icon-money', 0, 'N', 0);
INSERT INTO `x_menu` VALUES (4, 'finance/Billin', '/billin', NULL, 'Billin', '收入管理', 'el-icon-top', 3, 'Y', 0);
INSERT INTO `x_menu` VALUES (5, 'finance/Billout', '/billout', NULL, 'Billout', '支出管理', 'el-icon-bottom', 3, 'Y', 0);
INSERT INTO `x_menu` VALUES (6, 'finance/Card', '/card', NULL, 'Card', '银行卡管理', 'el-icon-bank-card', 3, 'Y', 0);
INSERT INTO `x_menu` VALUES (7, NULL, '/goal', NULL, 'Goal', '目标管理', 'el-icon-star', 0, 'N', 0);
INSERT INTO `x_menu` VALUES (8, 'goal/Index', '/goal', NULL, 'GoalIndex', '理财目标', 'el-icon-trophy', 7, 'Y', 0);
INSERT INTO `x_menu` VALUES (9, 'goal/Note', '/note', NULL, 'Note', '备忘录', 'el-icon-notebook-2', 7, 'Y', 0);
INSERT INTO `x_menu` VALUES (10, NULL, '/notice', NULL, 'Notice', '公告管理', 'el-icon-message', 0, 'N', 0);
INSERT INTO `x_menu` VALUES (11, 'notice/Index', '/notice', NULL, 'NoticeIndex', '公告列表', 'el-icon-chat-line-square', 10, 'Y', 0);

-- ----------------------------
-- Table structure for x_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `x_role_menu`;
CREATE TABLE `x_role_menu`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `role_id` int NOT NULL COMMENT '角色ID',
  `menu_id` int NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_role_menu_role`(`role_id` ASC) USING BTREE,
  INDEX `fk_role_menu_menu`(`menu_id` ASC) USING BTREE,
  CONSTRAINT `fk_role_menu_menu` FOREIGN KEY (`menu_id`) REFERENCES `x_menu` (`menu_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_role_menu_role` FOREIGN KEY (`role_id`) REFERENCES `x_role` (`role_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色菜单关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of x_role_menu
-- ----------------------------
INSERT INTO `x_role_menu` VALUES (1, 1, 1);
INSERT INTO `x_role_menu` VALUES (2, 1, 2);
INSERT INTO `x_role_menu` VALUES (3, 1, 3);
INSERT INTO `x_role_menu` VALUES (4, 1, 4);
INSERT INTO `x_role_menu` VALUES (5, 1, 5);
INSERT INTO `x_role_menu` VALUES (6, 1, 6);
INSERT INTO `x_role_menu` VALUES (7, 1, 7);
INSERT INTO `x_role_menu` VALUES (8, 1, 8);
INSERT INTO `x_role_menu` VALUES (9, 1, 9);
INSERT INTO `x_role_menu` VALUES (10, 1, 10);
INSERT INTO `x_role_menu` VALUES (11, 1, 11);

-- ----------------------------
-- Table structure for billin
-- ----------------------------
DROP TABLE IF EXISTS `billin`;
CREATE TABLE `billin`  (
  `ID` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `theme` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收入主题',
  `amount` decimal(10, 2) NOT NULL COMMENT '收入金额',
  `consume_date` datetime NOT NULL COMMENT '收入时间',
  `consume_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收入类型',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收入备注',
  `delete_flag` int NOT NULL DEFAULT 0 COMMENT '删除标识 0-未删除 1-已删除',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '收入表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for billout
-- ----------------------------
DROP TABLE IF EXISTS `billout`;
CREATE TABLE `billout`  (
  `ID` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `theme` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '支出主题',
  `amount` decimal(10, 2) NOT NULL COMMENT '支出金额',
  `consume_date` datetime NOT NULL COMMENT '支出时间',
  `consume_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '支出类型',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支出备注',
  `delete_flag` int NOT NULL DEFAULT 0 COMMENT '删除标识 0-未删除 1-已删除',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '支出表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for card
-- ----------------------------
DROP TABLE IF EXISTS `card`;
CREATE TABLE `card`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int NOT NULL COMMENT '用户ID',
  `card_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '银行卡号',
  `card_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '所属银行',
  `balance` decimal(15, 2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
  `card_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '卡户网点',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开卡时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '改卡时间',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '删除标识 0-未删除 1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_card_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_card_user` FOREIGN KEY (`user_id`) REFERENCES `x_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '银行卡表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for goal
-- ----------------------------
DROP TABLE IF EXISTS `goal`;
CREATE TABLE `goal`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int NOT NULL COMMENT '用户ID',
  `theme` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主题',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态 0-未开始 1-进行中 2-已完成',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '内容',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '删除标识 0-未删除 1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_goal_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_goal_user` FOREIGN KEY (`user_id`) REFERENCES `x_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '理财目标表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for note
-- ----------------------------
DROP TABLE IF EXISTS `note`;
CREATE TABLE `note`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int NOT NULL COMMENT '用户ID',
  `theme` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '内容',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '删除标识 0-未删除 1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_note_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_note_user` FOREIGN KEY (`user_id`) REFERENCES `x_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '备忘录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int NOT NULL COMMENT '用户ID',
  `theme` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告主题',
  `issue_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布日期',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '删除标识 0-未删除 1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_notice_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_notice_user` FOREIGN KEY (`user_id`) REFERENCES `x_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '公告表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;