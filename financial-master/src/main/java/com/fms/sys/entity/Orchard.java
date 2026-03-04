package com.fms.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 果园信息实体类
 */
@Data
@TableName("orchard")
public class Orchard implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 果园名称
     */
    private String name;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 营业时间
     */
    private String openTime;

    /**
     * 果园介绍
     */
    private String description;

    /**
     * 果园图片（JSON数组）
     */
    private String images;

    /**
     * 交通指南
     */
    private String trafficGuide;

    /**
     * 温馨提示
     */
    private String notice;

    /**
     * 状态 0-休园 1-营业
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
