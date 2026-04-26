package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Fruit;
import com.fms.sys.mapper.FruitMapper;
import com.fms.sys.service.IFruitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class FruitServiceImpl extends ServiceImpl<FruitMapper, Fruit> implements IFruitService {

    @Override
    public Page<Fruit> getFruitList(String name, Integer status, Integer current, Integer size) {
        Page<Fruit> page = new Page<>(current, size);
        QueryWrapper<Fruit> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("create_time");
        
        return this.page(page, wrapper);
    }
    
    @Override
    @Transactional
    public boolean updateStock(Long id, Integer stock) {
        Fruit existFruit = this.getById(id);
        if (existFruit == null) {
            return false;
        }
        
        existFruit.setStock(stock);
        existFruit.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(existFruit);
    }
    
    @Override
    @Transactional
    public boolean updatePrice(Long id, BigDecimal price) {
        Fruit existFruit = this.getById(id);
        if (existFruit == null) {
            return false;
        }
        
        existFruit.setPrice(price);
        existFruit.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(existFruit);
    }
}
