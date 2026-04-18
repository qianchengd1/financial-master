package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Coupon;
import com.fms.sys.mapper.CouponMapper;
import com.fms.sys.service.ICouponService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

    @Override
    public Page<Coupon> getCouponList(String name, Integer type, Integer status, Integer current, Integer size) {
        Page<Coupon> page = new Page<>(current, size);
        
        // 构建查询条件
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Coupon::getDeleted, 0);
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(Coupon::getName, name);
        }
        if (type != null) {
            wrapper.eq(Coupon::getType, type);
        }
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        wrapper.orderByDesc(Coupon::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public boolean addCoupon(Coupon coupon) {
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUsedCount(0);
        coupon.setDeleted(0);
        return this.save(coupon);
    }

    @Override
    public boolean updateCoupon(Coupon coupon) {
        return this.updateById(coupon);
    }

    @Override
    public boolean deleteCoupon(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Coupon existCoupon = this.getById(id);
        if (existCoupon == null) {
            return false;
        }
        existCoupon.setStatus(status);
        return this.updateById(existCoupon);
    }
}
