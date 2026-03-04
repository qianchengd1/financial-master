package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Orchard;
import com.fms.sys.mapper.OrchardMapper;
import com.fms.sys.service.IOrchardService;
import org.springframework.stereotype.Service;

@Service
public class OrchardServiceImpl extends ServiceImpl<OrchardMapper, Orchard> implements IOrchardService {
}
