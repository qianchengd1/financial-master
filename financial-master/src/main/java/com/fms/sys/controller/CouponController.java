package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Coupon;
import com.fms.sys.service.ICouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/coupon")
public class CouponController {

    @Autowired
    private ICouponService couponService;

    /**
     * 优惠券列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<Coupon>> list(@RequestParam(defaultValue = "1") Integer current,
                                     @RequestParam(defaultValue = "10") Integer size,
                                     @RequestParam(required = false) String name,
                                     @RequestParam(required = false) Integer type,
                                     @RequestParam(required = false) Integer status) {
        Page<Coupon> page = new Page<>(current, size);
        QueryWrapper<Coupon> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like("name", name);
        }
        if (type != null) {
            wrapper.eq("type", type);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Coupon> result = couponService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 添加优惠券
     */
    @PostMapping
    public Result<String> add(@RequestBody Coupon coupon) {
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUsedCount(0);
        coupon.setDeleted(0);
        boolean success = couponService.save(coupon);
        return success ? Result.success("添加成功") : Result.fail("添加失败");
    }

    /**
     * 修改优惠券
     */
    @PutMapping
    public Result<String> update(@RequestBody Coupon coupon) {
        boolean success = couponService.updateById(coupon);
        return success ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 删除优惠券
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = couponService.removeById(id);
        return success ? Result.success("删除成功") : Result.fail("删除失败");
    }

    /**
     * 启用/停用
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestBody Coupon coupon) {
        Coupon existCoupon = couponService.getById(id);
        if (existCoupon == null) {
            return Result.fail("优惠券不存在");
        }
        existCoupon.setStatus(coupon.getStatus());
        boolean success = couponService.updateById(existCoupon);
        return success ? Result.success("操作成功") : Result.fail("操作失败");
    }
}
