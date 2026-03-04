package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Fruit;
import com.fms.sys.mapper.FruitMapper;
import com.fms.sys.service.IFruitService;
import org.springframework.stereotype.Service;

@Service
public class FruitServiceImpl extends ServiceImpl<FruitMapper, Fruit> implements IFruitService {
}
