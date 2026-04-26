package com.fms.sys.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Coupon;
import com.fms.sys.service.ICouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
        Page<Coupon> result = couponService.getCouponList(name, type, status, current, size);
        return Result.success(result);
    }

    /**
     * 添加优惠券
     */
    @PostMapping
    public Result<String> add(@RequestBody Coupon coupon) {
        boolean success = couponService.addCoupon(coupon);
        return success ? Result.success("添加成功") : Result.fail("添加失败");
    }

    /**
     * 修改优惠券
     */
    @PutMapping
    public Result<String> update(@RequestBody Coupon coupon) {
        boolean success = couponService.updateCoupon(coupon);
        return success ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 删除优惠券
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = couponService.deleteCoupon(id);
        return success ? Result.success("删除成功") : Result.fail("删除失败");
    }

    /**
     * 启用/停用
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestBody Coupon coupon) {
        boolean success = couponService.updateStatus(id, coupon.getStatus());
        return success ? Result.success("操作成功") : Result.fail("操作失败");
    }
}
