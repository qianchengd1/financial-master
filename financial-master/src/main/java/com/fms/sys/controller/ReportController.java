package com.fms.sys.controller;

import com.fms.common.vo.Result;
import com.fms.sys.service.IReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private IReportService reportService;

    /**
     * 营收统计
     */
    @GetMapping("/revenue")
    public Result<Map<String, Object>> revenue(@RequestParam(defaultValue = "7") Integer days) {
        return Result.success(reportService.getRevenueStats(days));
    }

    /**
     * 订单统计
     */
    @GetMapping("/order")
    public Result<Map<String, Object>> order(@RequestParam(defaultValue = "7") Integer days) {
        return Result.success(reportService.getOrderStats(days));
    }
}
