package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fms.sys.entity.Coupon;

public interface ICouponService extends IService<Coupon> {
    
    /**
     * 获取优惠券列表（分页）
     */
    Page<Coupon> getCouponList(String name, Integer type, Integer status, Integer current, Integer size);
    
    /**
     * 添加优惠券
     */
    boolean addCoupon(Coupon coupon);
    
    /**
     * 修改优惠券
     */
    boolean updateCoupon(Coupon coupon);
    
    /**
     * 删除优惠券
     */
    boolean deleteCoupon(Long id);
    
    /**
     * 更新优惠券状态（启用/停用）
     */
    boolean updateStatus(Long id, Integer status);
}
