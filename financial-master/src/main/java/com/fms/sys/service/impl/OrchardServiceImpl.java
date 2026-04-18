package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Orchard;
import com.fms.sys.mapper.OrchardMapper;
import com.fms.sys.service.IOrchardService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OrchardServiceImpl extends ServiceImpl<OrchardMapper, Orchard> implements IOrchardService {

    @Override
    public Orchard getOrchardInfo() {
        // 获取第一条果园记录
        QueryWrapper<Orchard> wrapper = new QueryWrapper<>();
        wrapper.last("LIMIT 1");
        return this.getOne(wrapper);
    }

    @Override
    public boolean updateOrchardInfo(Orchard orchard) {
        orchard.setUpdateTime(LocalDateTime.now());
        return this.updateById(orchard);
    }
}
