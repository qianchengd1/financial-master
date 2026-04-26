package com.fms.sys.controller;

import com.fms.common.vo.Result;
import com.fms.sys.entity.Comment;
import com.fms.sys.entity.PickingOrder;
import com.fms.sys.service.IDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private IDashboardService dashboardService;

    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> result = dashboardService.getStats();
        return Result.success(result);
    }

    /**
     * 获取本周订单趋势
     */
    @GetMapping("/weekly-trend")
    public Result<List<Map<String, Object>>> getWeeklyTrend() {
        List<Map<String, Object>> result = dashboardService.getWeeklyTrend();
        return Result.success(result);
    }

    /**
     * 获取水果销量排行
     */
    @GetMapping("/fruit-ranking")
    public Result<List<Map<String, Object>>> getFruitRanking() {
        List<Map<String, Object>> result = dashboardService.getFruitRanking();
        return Result.success(result);
    }

    /**
     * 获取最新订单
     */
    @GetMapping("/recent-orders")
    public Result<List<PickingOrder>> getRecentOrders() {
        List<PickingOrder> orders = dashboardService.getRecentOrders();
        return Result.success(orders);
    }

    /**
     * 获取最新评论
     */
    @GetMapping("/recent-comments")
    public Result<List<Comment>> getRecentComments() {
        List<Comment> comments = dashboardService.getRecentComments();
        return Result.success(comments);
    }
}
