package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Comment;
import com.fms.sys.entity.PickingOrder;
import com.fms.sys.service.ICommentService;
import com.fms.sys.service.IPickingOrderService;
import com.fms.sys.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private IPickingOrderService orderService;

    @Autowired
    private IUserService userService;

    @Autowired
    private ICommentService commentService;

    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> result = new HashMap<>();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        // 1. 今日订单数
        QueryWrapper<PickingOrder> orderWrapper = new QueryWrapper<>();
        orderWrapper.eq("deleted", 0);
        orderWrapper.apply("DATE(create_time) = {0}", today);
        long todayOrders = orderService.count(orderWrapper);
        result.put("todayOrders", todayOrders);

        // 2. 今日收入（已支付/已完成订单）
        List<PickingOrder> todayPaidOrders = orderService.list(new QueryWrapper<PickingOrder>()
                .eq("deleted", 0)
                .apply("DATE(create_time) = {0}", today)
                .ge("status", 1));
        
        BigDecimal todayIncome = todayPaidOrders.stream()
                .map(PickingOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("todayIncome", todayIncome);

        // 3. 累计访客（用总用户数代替）
        long totalUsers = userService.count();
        result.put("todayVisitors", totalUsers);

        // 4. 待处理订单 (status = 0)
        QueryWrapper<PickingOrder> pendingWrapper = new QueryWrapper<>();
        pendingWrapper.eq("status", 0);
        long pendingOrders = orderService.count(pendingWrapper);
        result.put("pendingOrders", pendingOrders);

        return Result.success(result);
    }

    /**
     * 获取本周订单趋势
     */
    @GetMapping("/weekly-trend")
    public Result<List<Map<String, Object>>> getWeeklyTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        // 获取过去7天的数据
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);
            
            QueryWrapper<PickingOrder> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            wrapper.apply("DATE(create_time) = {0}", dateStr);
            long count = orderService.count(wrapper);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", dateStr);
            dayData.put("count", count);
            result.add(dayData);
        }
        
        return Result.success(result);
    }

    /**
     * 获取水果销量排行
     */
    @GetMapping("/fruit-ranking")
    public Result<List<Map<String, Object>>> getFruitRanking() {
        // 由于没有订单明细表，这里返回空列表
        // 实际项目中需要从 order_item 表统计
        return Result.success(new ArrayList<>());
    }

    /**
     * 获取最新订单
     */
    @GetMapping("/recent-orders")
    public Result<List<PickingOrder>> getRecentOrders() {
        QueryWrapper<PickingOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("create_time");
        wrapper.last("LIMIT 5");
        List<PickingOrder> orders = orderService.list(wrapper);
        return Result.success(orders);
    }

    /**
     * 获取最新评论
     */
    @GetMapping("/recent-comments")
    public Result<List<Comment>> getRecentComments() {
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("create_time");
        wrapper.last("LIMIT 5");
        List<Comment> comments = commentService.list(wrapper);
        return Result.success(comments);
    }
}
