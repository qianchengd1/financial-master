package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.PickingOrder;
import com.fms.sys.mapper.PickingOrderMapper;
import com.fms.sys.service.IPickingOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PickingOrderServiceImpl extends ServiceImpl<PickingOrderMapper, PickingOrder> implements IPickingOrderService {

    @Override
    public Page<PickingOrder> getOrderList(String orderNo, String contactName, Integer status, String pickingDate, Integer current, Integer size) {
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
        
        return this.page(page, wrapper);
    }
    
    @Override
    @Transactional
    public boolean confirmOrder(Long id) {
        PickingOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        
        // 状态 0-待支付 1-已支付待确认 2-已确认 3-服务完成 4-已取消 5-退款中 6-已退款
        if (order.getStatus() != 1) {
            return false;
        }
        
        order.setStatus(2);
        order.setConfirmTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
    
    @Override
    @Transactional
    public boolean completeOrder(Long id) {
        PickingOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        
        if (order.getStatus() != 2) {
            return false;
        }
        
        order.setStatus(3);
        order.setCompleteTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
    
    @Override
    @Transactional
    public boolean refundOrder(Long id, BigDecimal refundAmount, String refundReason) {
        PickingOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        
        if (order.getStatus() != 5) {
            return false;
        }
        
        // 退款审核通过
        order.setStatus(6);
        order.setRefundTime(LocalDateTime.now());
        order.setRefundAmount(refundAmount);
        order.setRefundReason(refundReason);
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
    
    @Override
    @Transactional
    public boolean cancelOrder(Long id, String cancelReason) {
        PickingOrder order = this.getById(id);
        if (order == null) {
            return false;
        }
        
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            return false;
        }
        
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(cancelReason);
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
}
