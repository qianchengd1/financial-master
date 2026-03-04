package com.fms.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 水果配置实体类
 */
@Data
@TableName("fruit")
public class Fruit implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 水果名称
     */
    private String name;

    /**
     * 品种
     */
    private String variety;

    /**
     * 采摘单价（元/斤）
     */
    private BigDecimal price;

    /**
     * 可采摘库存（斤）
     */
    private Integer stock;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 采摘季节
     */
    private String season;

    /**
     * 描述
     */
    private String description;

    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 分类：水果/蔬菜
     */
    private String category;

    /**
     * 状态 0-下架 1-上架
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

    /**
     * 删除标识
     */
    private Integer deleted;
}
