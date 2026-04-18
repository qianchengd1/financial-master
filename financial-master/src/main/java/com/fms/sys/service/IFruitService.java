package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fms.sys.entity.Fruit;

import java.math.BigDecimal;

public interface IFruitService extends IService<Fruit> {

    /**
     * 获取水果列表（分页）
     */
    Page<Fruit> getFruitList(String name, Integer status, Integer current, Integer size);

    /**
     * 更新库存
     */
    boolean updateStock(Long id, Integer stock);

    /**
     * 调整价格
     */
    boolean updatePrice(Long id, BigDecimal price);
}
