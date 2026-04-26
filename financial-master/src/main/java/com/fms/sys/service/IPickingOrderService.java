package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fms.sys.entity.PickingOrder;

import java.math.BigDecimal;

public interface IPickingOrderService extends IService<PickingOrder> {

    /**
     * 获取订单列表（分页）
     */
    Page<PickingOrder> getOrderList(String orderNo, String contactName, Integer status, String pickingDate, Integer current, Integer size);

    /**
     * 确认订单
     */
    boolean confirmOrder(Long id);

    /**
     * 完成订单
     */
    boolean completeOrder(Long id);

    /**
     * 审核退款
     */
    boolean refundOrder(Long id, BigDecimal refundAmount, String refundReason);

    /**
     * 取消订单
     */
    boolean cancelOrder(Long id, String cancelReason);
}
