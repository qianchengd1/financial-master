package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.*;
import com.fms.sys.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    private IOrchardService orchardService;

    @Autowired
    private IActivityService activityService;

    @Autowired
    private IFruitService fruitService;

    @Autowired
    private IPickingOrderService orderService;

    @Autowired
    private ICommentService commentService;

    @Autowired
    private IScheduleService scheduleService;

    @Autowired
    private ICouponService couponService;

    /**
     * 首页聚合数据
     */
    @GetMapping("/home")
    public Result<Map<String, Object>> getHomeData() {
        Map<String, Object> data = new HashMap<>();

        // 1. 果园基本信息
        Orchard orchard = orchardService.getOne(new QueryWrapper<Orchard>().last("LIMIT 1"));
        data.put("orchard", orchard);

        // 2. 热门活动 (取最新的3个)
        List<Activity> activities = activityService.list(new QueryWrapper<Activity>()
                .eq("status", 1) // 上架状态
                .orderByDesc("create_time")
                .last("LIMIT 3"));
        data.put("activities", activities);

        // 3. 推荐水果 (取最新的4个)
        List<Fruit> fruits = fruitService.list(new QueryWrapper<Fruit>()
                .eq("deleted", 0)
                .orderByDesc("create_time")
                .last("LIMIT 4"));
        data.put("fruits", fruits);

        return Result.success(data);
    }

    /**
     * 查询可预约日期
     */
    @GetMapping("/schedule/available")
    public Result<List<Schedule>> getAvailableSchedule() {
        // 查询未来7天的排班
        // 这里简单查询所有启用的排班
        List<Schedule> schedules = scheduleService.list(new QueryWrapper<Schedule>()
                .eq("status", 1)
                .orderByAsc("date"));
        return Result.success(schedules);
    }

    /**
     * 提交预约订单
     */
    @PostMapping("/order/submit")
    public Result<String> submitOrder(@RequestBody PickingOrder order) {
        order.setOrderNo("PO" + System.currentTimeMillis());
        order.setStatus(0); // 待支付
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        // 处理优惠券
if (order.getCouponId() != null) {
            Coupon coupon = couponService.getById(order.getCouponId());
            if (coupon == null) {
                return Result.fail("优惠券不存在");
            }
            
            // 检查优惠券状态
            if (coupon.getStatus() != 1) {
                return Result.fail("优惠券已停用");
            }
            
            // 检查优惠券有效期
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
                return Result.fail("优惠券不在有效期内");
            }
            
            // 检查订单金额是否满足最低要求
            if (order.getTotalAmount().compareTo(coupon.getMinOrderAmount()) < 0) {
                return Result.fail("订单金额不满足优惠券使用条件");
            }
            
            // 计算优惠金额
            BigDecimal discountAmount = BigDecimal.ZERO;
            if (coupon.getType() == 1) {
                // 满减券
                discountAmount = coupon.getAmount();
            } else if (coupon.getType() == 2) {
                // 折扣券
                discountAmount = order.getTotalAmount().multiply(BigDecimal.ONE.subtract(coupon.getDiscount()));
            }
            
            // 设置优惠金额
            order.setDiscountAmount(discountAmount);
            
            // 计算实付金额
            BigDecimal paidAmount = order.getTotalAmount().subtract(discountAmount);
            if (paidAmount.compareTo(BigDecimal.ZERO) < 0) {
                paidAmount = BigDecimal.ZERO;
            }
            order.setPaidAmount(paidAmount);
            
            // 更新优惠券使用数量
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponService.updateById(coupon);
        } else {
            // 没有使用优惠券，实付金额等于订单金额
            order.setPaidAmount(order.getTotalAmount());
        }
        
        boolean success = orderService.save(order);
        return success ? Result.success(order.getOrderNo()) : Result.fail("预约失败");
    }

    /**
     * 我的订单列表
     */
    @GetMapping("/order/my")
    public Result<Page<PickingOrder>> getMyOrders(@RequestParam Integer userId,
                                                  @RequestParam(defaultValue = "1") Integer current,
                                                  @RequestParam(defaultValue = "10") Integer size,
                                                  @RequestParam(required = false) Integer status) {
        Page<PickingOrder> page = new Page<>(current, size);
        QueryWrapper<PickingOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        
        Page<PickingOrder> result = orderService.page(page, wrapper);
        
        // 查询每个订单是否已评价
        for (PickingOrder order : result.getRecords()) {
            long commentCount = commentService.count(new QueryWrapper<Comment>()
                    .eq("order_id", order.getId())
                    .eq("deleted", 0));
            order.setHasComment(commentCount > 0);
        }
        
        return Result.success(result);
    }

    /**
     * 水果列表（分页）
     */
    @GetMapping("/fruit/list")
    public Result<Page<Fruit>> getFruitList(@RequestParam(defaultValue = "1") Integer current,
                                            @RequestParam(defaultValue = "8") Integer size,
                                            @RequestParam(required = false) String name,
                                            @RequestParam(required = false) String category) {
        Page<Fruit> page = new Page<>(current, size);
        QueryWrapper<Fruit> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.eq("status", 1); // 只查询上架的水果
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        // 如果未指定 category，不进行过滤，显示所有类型
        if (category != null && !category.isEmpty()) {
            if (!"all".equals(category)) { // "all" 或 null 都表示查询所有
                 wrapper.eq("category", category);
            }
        }
        wrapper.orderByDesc("create_time");
        
        Page<Fruit> result = fruitService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 活动列表（分页）
     */
    @GetMapping("/activity/list")
    public Result<Page<Activity>> getActivityList(@RequestParam(defaultValue = "1") Integer current,
                                                  @RequestParam(defaultValue = "10") Integer size) {
        Page<Activity> page = new Page<>(current, size);
        QueryWrapper<Activity> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 只查询上架的活动
        wrapper.orderByDesc("create_time");
        
        Page<Activity> result = activityService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 获取可用优惠券列表
     */
    @GetMapping("/coupon/available")
    public Result<List<Coupon>> getAvailableCoupons(@RequestParam BigDecimal orderAmount) {
        LocalDateTime now = LocalDateTime.now();
        List<Coupon> coupons = couponService.list(new QueryWrapper<Coupon>()
                .eq("status", 1) // 启用状态
                .le("min_order_amount", orderAmount) // 订单金额满足最低要求
                .le("start_time", now) // 已开始
                .ge("end_time", now) // 未过期
                .orderByDesc("create_time"));
        return Result.success(coupons);
    }

    /**
     * 提交评价
     */
    @PostMapping("/comment/submit")
    public Result<String> submitComment(@RequestBody Comment comment) {
        comment.setStatus(0); // 待审核
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        comment.setDeleted(0);
        
        boolean success = commentService.save(comment);
        return success ? Result.success("评价提交成功，等待审核") : Result.fail("评价提交失败");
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

        PickingOrder order = orderService.getById(orderId);
        if (order == null) {
            return Result.fail("订单不存在");
        }

        if (order.getStatus() != 0) {
            return Result.fail("订单状态不正确");
        }

        // 更新状态为待确认
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setPayMethod("1"); // 模拟微信支付
        order.setPaidAmount(order.getTotalAmount()); // 全额支付
        
        boolean success = orderService.updateById(order);
        return success ? Result.success("支付成功") : Result.fail("支付失败");
    }
}
