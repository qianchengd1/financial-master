package com.fms.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fms.sys.entity.Fruit;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FruitMapper extends BaseMapper<Fruit> {
}
