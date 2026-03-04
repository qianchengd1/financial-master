package com.fms.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单明细实体类
 */
@Data
@TableName("order_item")
public class OrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 水果ID
     */
    private Long fruitId;

    /**
     * 水果名称
     */
    private String fruitName;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 数量（斤）
     */
    private BigDecimal quantity;

    /**
     * 小计金额
     */
    private BigDecimal amount;
}
