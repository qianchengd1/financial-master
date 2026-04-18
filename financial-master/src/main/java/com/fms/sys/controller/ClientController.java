package com.fms.sys.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.*;
import com.fms.sys.service.IClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户端控制器
 */
@RestController
@RequestMapping("/client")
public class ClientController {

    @Autowired
    private IClientService clientService;

    /**
     * 首页聚合数据
     */
    @GetMapping("/home")
    public Result<Map<String, Object>> getHomeData() {
        Map<String, Object> data = clientService.getHomeData();
        return Result.success(data);
    }

    /**
     * 查询可预约日期
     */
    @GetMapping("/schedule/available")
    public Result<List<Schedule>> getAvailableSchedule() {
        List<Schedule> schedules = clientService.getAvailableSchedule();
        return Result.success(schedules);
    }

    /**
     * 提交预约订单
     */
    @PostMapping("/order/submit")
    public Result<String> submitOrder(@RequestBody PickingOrder order) {
        boolean success = clientService.submitOrder(order);
        if (success) {
            return Result.success(order.getOrderNo());
        }
        return Result.fail("预约失败");
    }

    /**
     * 我的订单列表
     */
    @GetMapping("/order/my")
    public Result<Page<PickingOrder>> getMyOrders(@RequestParam Integer userId,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(defaultValue = "1") Integer current,
                                                  @RequestParam(defaultValue = "10") Integer size) {
        Page<PickingOrder> page = clientService.getMyOrders(userId, status, current, size);
        return Result.success(page);
    }

    /**
     * 水果详情
     */
    @GetMapping("/fruit/{id}")
    public Result<Fruit> getFruitDetail(@PathVariable Long id) {
        Fruit fruit = clientService.getFruitDetail(id);
        if (fruit == null) {
            return Result.fail("水果不存在");
        }
        return Result.success(fruit);
    }

    /**
     * 水果列表（分页）
     */
    @GetMapping("/fruit/list")
    public Result<Page<Fruit>> getFruitList(@RequestParam(required = false) String name,
                                            @RequestParam(required = false) String category,
                                            @RequestParam(defaultValue = "1") Integer current,
                                            @RequestParam(defaultValue = "10") Integer size) {
        Page<Fruit> page = clientService.getFruitList(name, category, current, size);
        return Result.success(page);
    }

    /**
     * 活动列表（分页）
     */
    @GetMapping("/activity/list")
    public Result<List<Activity>> getActivityList() {
        List<Activity> activities = clientService.getActivityList();
        return Result.success(activities);
    }

    /**
     * 获取可用优惠券列表
     */
    @GetMapping("/coupon/available")
    public Result<List<Coupon>> getAvailableCoupons(@RequestParam BigDecimal orderAmount) {
        List<Coupon> coupons = clientService.getAvailableCoupons(orderAmount);
        return Result.success(coupons);
    }

    /**
     * 获取我的优惠券列表
     */
    @GetMapping("/coupon/my")
    public Result<List<Map<String, Object>>> getMyCoupons(@RequestParam Integer userId) {
        List<Map<String, Object>> coupons = clientService.getMyCoupons(userId);
        return Result.success(coupons);
    }

    /**
     * 获取可领取的优惠券列表
     */
    @GetMapping("/coupon/claimable")
    public Result<List<Map<String, Object>>> getClaimableCoupons(@RequestParam(required = false) Integer userId) {
        List<Map<String, Object>> coupons = clientService.getClaimableCoupons(userId);
        return Result.success(coupons);
    }

    /**
     * 领取优惠券
     */
    @PostMapping("/coupon/claim")
    public Result<String> claimCoupon(@RequestBody Map<String, Object> params) {
        Integer userId = (Integer) params.get("userId");
        Long couponId = ((Number) params.get("couponId")).longValue();
        
        if (userId == null || couponId == null) {
            return Result.fail("参数不完整");
        }
        
        boolean success = clientService.claimCoupon(userId, couponId);
        if (success) {
            return Result.success("领取成功");
        }
        return Result.fail("领取失败");
    }

    /**
     * 提交评价
     */
    @PostMapping("/comment/submit")
    public Result<String> submitComment(@RequestBody Comment comment) {
        boolean success = clientService.submitComment(comment);
        if (success) {
            return Result.success("评价提交成功");
        }
        return Result.fail("评价提交失败");
    }

    /**
     * 订单支付（模拟）
     */
    @PostMapping("/order/pay")
    public Result<String> payOrder(@RequestBody Map<String, Object> params) {
        Integer orderId = (Integer) params.get("orderId");
        if (orderId == null) {
            return Result.fail("订单ID不能为空");
        }

        boolean success = clientService.payOrder(orderId);
        if (success) {
            return Result.success("支付成功");
        }
        return Result.fail("支付失败");
    }

    /**
     * 取消订单
     */
    @PostMapping("/order/cancel")
    public Result<String> cancelOrder(@RequestBody Map<String, Object> params) {
        Integer orderId = (Integer) params.get("orderId");
        String cancelReason = (String) params.get("cancelReason");
        
        if (orderId == null) {
            return Result.fail("订单ID不能为空");
        }

        boolean success = clientService.cancelOrder(orderId, cancelReason);
        if (success) {
            return Result.success("订单取消成功");
        }
        return Result.fail("订单取消失败");
    }
}
