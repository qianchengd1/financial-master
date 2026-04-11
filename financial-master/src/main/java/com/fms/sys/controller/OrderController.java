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
        Page<PickingOrder> page = new Page<>(current, size);
        QueryWrapper<PickingOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like("order_no", orderNo);
        }
        if (contactName != null && !contactName.isEmpty()) {
            wrapper.like("contact_name", contactName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        if (pickingDate != null && !pickingDate.isEmpty()) {
            wrapper.eq("picking_date", pickingDate);
        }
        wrapper.orderByDesc("create_time");
        Page<PickingOrder> result = orderService.page(page, wrapper);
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
        PickingOrder order = orderService.getById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        // 状态 0-待支付 1-已支付待确认 2-已确认 3-服务完成 4-已取消 5-退款中 6-已退款
        if (order.getStatus() != 1) {
            return Result.fail("订单状态不正确");
        }
        order.setStatus(2);
        order.setConfirmTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        boolean success = orderService.updateById(order);
        return success ? Result.success("确认成功") : Result.fail("确认失败");
    }

    /**
     * 完成订单
     */
    @PutMapping("/{id}/complete")
    public Result<String> complete(@PathVariable Long id) {
        PickingOrder order = orderService.getById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (order.getStatus() != 2) {
            return Result.fail("订单状态不正确");
        }
        order.setStatus(3);
        order.setCompleteTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        boolean success = orderService.updateById(order);
        return success ? Result.success("完成成功") : Result.fail("完成失败");
    }

    /**
     * 审核退款
     */
    @PutMapping("/{id}/refund")
    public Result<String> refund(@PathVariable Long id, @RequestBody PickingOrder refundOrder) {
        PickingOrder order = orderService.getById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (order.getStatus() != 5) {
            return Result.fail("订单状态不正确");
        }
        // 退款审核通过
        order.setStatus(6);
        order.setRefundTime(LocalDateTime.now());
        order.setRefundAmount(refundOrder.getRefundAmount());
        order.setRefundReason(refundOrder.getRefundReason());
        order.setUpdateTime(LocalDateTime.now());
        boolean success = orderService.updateById(order);
        return success ? Result.success("退款成功") : Result.fail("退款失败");
    }

    /**
     * 取消订单
     */
    @PutMapping("/{id}/cancel")
    public Result<String> cancel(@PathVariable Long id, @RequestBody PickingOrder cancelOrder) {
        PickingOrder order = orderService.getById(id);
        if (order == null) {
            return Result.fail("订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            return Result.fail("订单状态不正确");
        }
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(cancelOrder.getCancelReason());
        order.setUpdateTime(LocalDateTime.now());
        boolean success = orderService.updateById(order);
        return success ? Result.success("取消成功") : Result.fail("取消失败");
    }
}