-- 修复优惠券表中 discount 字段的错误数据
-- 将过大的折扣值（如100）转换为合理的折扣值（如0.1-0.99）

USE `financial`;

-- 修复 discount 值过大的记录（将100转换为0.1表示1折）
UPDATE coupon SET discount = 0.1 WHERE discount >= 10;

-- 修改 discount 字段类型，允许更大的范围（虽然前端已限制，但为了保险）
ALTER TABLE coupon MODIFY COLUMN discount DECIMAL(5,2) COMMENT '折扣率（折扣券）';

-- 查看修复后的数据
SELECT id, name, type, amount, discount, min_order_amount FROM coupon;
