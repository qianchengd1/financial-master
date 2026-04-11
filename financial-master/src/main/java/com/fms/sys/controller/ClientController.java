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

    @Autowired
    private IUserCouponService userCouponService;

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
        
        // 验证预约日期是否有效
        if (order.getPickingDate() == null) {
            return Result.fail("请选择采摘日期");
        }
        
        // 获取该日期的预约配置
        Schedule schedule = scheduleService.getOne(new QueryWrapper<Schedule>()
                .eq("date", order.getPickingDate())
                .eq("status", 1));
        
        if (schedule == null) {
            return Result.fail("该日期不可预约或已关闭");
        }
        
        // 检查预约人数是否超过最大容量
        if (order.getPersons() > schedule.getMaxCapacity()) {
            return Result.fail("预约人数超过当日最大容量" + schedule.getMaxCapacity() + "人");
        }
        
        // 检查当前已预约人数是否已满
        if (schedule.getBookedCount() + order.getPersons() > schedule.getMaxCapacity()) {
            return Result.fail("该日期剩余可预约名额不足，当前已预约" + schedule.getBookedCount() + "人，最大容量" + schedule.getMaxCapacity() + "人");
        }
        
        // 处理优惠券
        if (order.getCouponId() != null) {
            // 检查用户是否拥有该优惠券
            UserCoupon userCoupon = userCouponService.getOne(new QueryWrapper<UserCoupon>()
                    .eq("user_id", order.getUserId())
                    .eq("coupon_id", order.getCouponId())
                    .eq("status", 0)); // 未使用状态
            
            if (userCoupon == null) {
                return Result.fail("您没有该优惠券或优惠券已使用");
            }
            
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
                return Result.fail("订单金额不满足优惠券使用条件，最低需满" + coupon.getMinOrderAmount() + "元");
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
            
            // 标记用户优惠券为已使用
            userCoupon.setStatus(1); // 已使用
            userCoupon.setUseTime(now);
            userCoupon.setOrderId(order.getId());
            userCouponService.updateById(userCoupon);
        } else {
            // 没有使用优惠券，实付金额等于订单金额
            order.setPaidAmount(order.getTotalAmount());
        }
        
        boolean success = orderService.save(order);
        if (success) {
            // 更新预约配置中的已预约人数
            schedule.setBookedCount(schedule.getBookedCount() + order.getPersons());
            scheduleService.updateById(schedule);
            return Result.success(order.getOrderNo());
        }
        return Result.fail("预约失败");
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
        wrapper.eq("deleted", 0);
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
     * 水果详情
     */
    @GetMapping("/fruit/{id}")
    public Result<Fruit> getFruitDetail(@PathVariable Long id) {
        Fruit fruit = fruitService.getById(id);
        if (fruit == null) {
            return Result.fail("水果不存在");
        }
        return Result.success(fruit);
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
     * 获取我的优惠券列表
     */
    @GetMapping("/coupon/my")
    public Result<List<Map<String, Object>>> getMyCoupons(@RequestParam Integer userId) {
        LocalDateTime now = LocalDateTime.now();
        
        // 查询用户的所有优惠券
        List<UserCoupon> userCoupons = userCouponService.list(new QueryWrapper<UserCoupon>()
                .eq("user_id", userId)
                .orderByDesc("create_time"));
        
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        for (UserCoupon userCoupon : userCoupons) {
            Coupon coupon = couponService.getById(userCoupon.getCouponId());
            if (coupon == null) {
                continue;
            }
            
            Map<String, Object> couponData = new HashMap<>();
            couponData.put("id", userCoupon.getId());
            couponData.put("couponId", coupon.getId());
            couponData.put("name", coupon.getName());
            couponData.put("type", coupon.getType());
            couponData.put("amount", coupon.getAmount());
            couponData.put("discount", coupon.getDiscount());
            couponData.put("minOrderAmount", coupon.getMinOrderAmount());
            couponData.put("minAmount", coupon.getMinOrderAmount());
            couponData.put("startTime", coupon.getStartTime());
            couponData.put("endTime", coupon.getEndTime());
            couponData.put("status", userCoupon.getStatus());
            couponData.put("useTime", userCoupon.getUseTime());
            couponData.put("createTime", userCoupon.getCreateTime());
            
            // 检查是否过期
            if (userCoupon.getStatus() == 0 && now.isAfter(coupon.getEndTime())) {
                couponData.put("status", 2); // 标记为已过期
            }
            
            result.add(couponData);
        }
        
        return Result.success(result);
    }

    /**
     * 获取可领取的优惠券列表
     */
    @GetMapping("/coupon/claimable")
    public Result<List<Map<String, Object>>> getClaimableCoupons(@RequestParam(required = false) Integer userId) {
        LocalDateTime now = LocalDateTime.now();
        
        // 查询所有可领取的优惠券
        List<Coupon> coupons = couponService.list(new QueryWrapper<Coupon>()
                .eq("status", 1) // 启用状态
                .le("start_time", now) // 已开始
                .ge("end_time", now) // 未过期
                .orderByDesc("create_time"));
        
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        for (Coupon coupon : coupons) {
            Map<String, Object> couponData = new HashMap<>();
            couponData.put("id", coupon.getId());
            couponData.put("name", coupon.getName());
            couponData.put("type", coupon.getType());
            couponData.put("amount", coupon.getAmount());
            couponData.put("discount", coupon.getDiscount());
            couponData.put("minOrderAmount", coupon.getMinOrderAmount());
            couponData.put("minAmount", coupon.getMinOrderAmount());
            couponData.put("startTime", coupon.getStartTime());
            couponData.put("endTime", coupon.getEndTime());
            couponData.put("totalCount", coupon.getTotalCount());
            couponData.put("usedCount", coupon.getUsedCount());
            
            // 计算剩余数量
            int remainingCount = coupon.getTotalCount() - coupon.getUsedCount();
            couponData.put("remainingCount", remainingCount);
            
            // 如果提供了userId，检查用户是否已领取
            if (userId != null) {
                long userCouponCount = userCouponService.count(new QueryWrapper<UserCoupon>()
                        .eq("user_id", userId)
                        .eq("coupon_id", coupon.getId()));
                couponData.put("claimed", userCouponCount > 0);
            } else {
                couponData.put("claimed", false);
            }
            
            result.add(couponData);
        }
        
        return Result.success(result);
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
        
        // 检查优惠券是否存在
        Coupon coupon = couponService.getById(couponId);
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
            return Result.fail("优惠券不在领取时间内");
        }
        
        // 检查是否已领完
        if (coupon.getUsedCount() >= coupon.getTotalCount()) {
            return Result.fail("优惠券已领完");
        }
        
        // 检查用户是否已领取
        long userCouponCount = userCouponService.count(new QueryWrapper<UserCoupon>()
                .eq("user_id", userId)
                .eq("coupon_id", couponId));
        if (userCouponCount > 0) {
            return Result.fail("您已领取过该优惠券");
        }
        
        // 创建用户优惠券记录
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0); // 未使用
        userCoupon.setCreateTime(now);
        
        boolean success = userCouponService.save(userCoupon);
        if (success) {
            // 更新优惠券使用数量
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponService.updateById(coupon);
            return Result.success("领取成功");
        }
        
        return Result.fail("领取失败");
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

        PickingOrder order = orderService.getById(orderId);
        if (order == null) {
            return Result.fail("订单不存在");
        }

        // 只有待支付、已支付待确认、已确认的订单可以取消
        if (order.getStatus() != 0 && order.getStatus() != 1 && order.getStatus() != 2) {
            return Result.fail("该订单状态不允许取消");
        }

        // 更新订单状态为已取消
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(cancelReason != null ? cancelReason : "用户主动取消");
        order.setUpdateTime(LocalDateTime.now());
        
        boolean success = orderService.updateById(order);
        
        if (success) {
            // 恢复预约配置中的已预约人数
            if (order.getPickingDate() != null) {
                Schedule schedule = scheduleService.getOne(new QueryWrapper<Schedule>()
                        .eq("date", order.getPickingDate()));
                if (schedule != null && schedule.getBookedCount() >= order.getPersons()) {
                    schedule.setBookedCount(schedule.getBookedCount() - order.getPersons());
                    scheduleService.updateById(schedule);
                }
            }
            
            // 如果使用了优惠券，恢复优惠券使用数量
            if (order.getCouponId() != null) {
                Coupon coupon = couponService.getById(order.getCouponId());
                if (coupon != null && coupon.getUsedCount() > 0) {
                    coupon.setUsedCount(coupon.getUsedCount() - 1);
                    couponService.updateById(coupon);
                }
            }
            
            return Result.success("订单取消成功");
        }
        
        return Result.fail("订单取消失败");
    }
}
