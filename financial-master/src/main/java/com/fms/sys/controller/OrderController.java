package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.PickingOrder;
import com.fms.sys.service.IPickingOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private IPickingOrderService orderService;

    /**
     * 订单列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<PickingOrder>> list(@RequestParam(defaultValue = "1") Integer current,
                                           @RequestParam(defaultValue = "10") Integer size,
                                           @RequestParam(required = false) String orderNo,
                                           @RequestParam(required = false) String contactName,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(required = false) String pickingDate) {
        Page<PickingOrder> result = orderService.getOrderList(orderNo, contactName, status, pickingDate, current, size);
        return Result.success(result);
    }

    /**
     * 订单详情
     */
    @GetMapping("/{id}")
    public Result<PickingOrder> detail(@PathVariable Long id) {
        PickingOrder order = orderService.getById(id);
        return order != null ? Result.success(order) : Result.fail("订单不存在");
    }

    /**
     * 确认订单
     */
    @PutMapping("/{id}/confirm")
    public Result<String> confirm(@PathVariable Long id) {
        boolean success = orderService.confirmOrder(id);
        return success ? Result.success("确认成功") : Result.fail("确认失败");
    }

    /**
     * 完成订单
     */
    @PutMapping("/{id}/complete")
    public Result<String> complete(@PathVariable Long id) {
        boolean success = orderService.completeOrder(id);
        return success ? Result.success("完成成功") : Result.fail("完成失败");
    }

    /**
     * 审核退款
     */
    @PutMapping("/{id}/refund")
    public Result<String> refund(@PathVariable Long id, @RequestBody PickingOrder refundOrder) {
        boolean success = orderService.refundOrder(id, refundOrder.getRefundAmount(), refundOrder.getRefundReason());
        return success ? Result.success("退款成功") : Result.fail("退款失败");
    }

    /**
     * 取消订单
     */
    @PutMapping("/{id}/cancel")
    public Result<String> cancel(@PathVariable Long id, @RequestBody PickingOrder cancelOrder) {
        boolean success = orderService.cancelOrder(id, cancelOrder.getCancelReason());
        return success ? Result.success("取消成功") : Result.fail("取消失败");
    }
}