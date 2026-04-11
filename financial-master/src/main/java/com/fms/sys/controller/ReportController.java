package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fms.common.vo.Result;
import com.fms.sys.entity.PickingOrder;
import com.fms.sys.service.IPickingOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private IPickingOrderService orderService;

    /**
     * 营收统计
     */
    @GetMapping("/revenue")
    public Result<Map<String, Object>> revenue(@RequestParam(defaultValue = "7") Integer days) {
        Map<String, Object> result = new HashMap<>();
        List<String> dateList = new ArrayList<>();
        List<BigDecimal> incomeList = new ArrayList<>();
        List<BigDecimal> expenseList = new ArrayList<>();
        List<BigDecimal> profitList = new ArrayList<>();

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            String dateStr = date.format(formatter);
            dateList.add(dateStr);

            // 查询当天的收入 (从PickingOrder)
            QueryWrapper<PickingOrder> incomeWrapper = new QueryWrapper<>();
            incomeWrapper.eq("deleted", 0);
            incomeWrapper.apply("DATE(create_time) = {0}", dateStr);
            // 假设状态为2的订单是有效收入 (已确认)
            incomeWrapper.ge("status", 2);
            List<PickingOrder> orders = orderService.list(incomeWrapper);
            BigDecimal dailyIncome = orders.stream()
                    .map(PickingOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            incomeList.add(dailyIncome);

            // 暂时没有支出数据，设为0
            BigDecimal dailyExpense = BigDecimal.ZERO;
            expenseList.add(dailyExpense);

            // 计算利润
            profitList.add(dailyIncome.subtract(dailyExpense));
        }

        result.put("dates", dateList);
        result.put("income", incomeList);
        result.put("expense", expenseList);
        result.put("profit", profitList);

        return Result.success(result);
    }

    /**
     * 订单统计
     */
    @GetMapping("/order")
    public Result<Map<String, Object>> order(@RequestParam(defaultValue = "7") Integer days) {
        Map<String, Object> result = new HashMap<>();
        List<String> dateList = new ArrayList<>();
        List<Integer> orderCountList = new ArrayList<>();
        List<BigDecimal> orderAmountList = new ArrayList<>();

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            String dateStr = date.format(formatter);
            dateList.add(dateStr);

            QueryWrapper<PickingOrder> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            wrapper.apply("DATE(create_time) = {0}", dateStr);
            List<PickingOrder> orders = orderService.list(wrapper);
            
            orderCountList.add(orders.size());
            
            BigDecimal dailyAmount = orders.stream()
                    .map(PickingOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            orderAmountList.add(dailyAmount);
        }

        result.put("dates", dateList);
        result.put("count", orderCountList);
        result.put("amount", orderAmountList);

        return Result.success(result);
    }
}
