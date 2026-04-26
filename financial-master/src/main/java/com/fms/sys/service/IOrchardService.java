package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fms.sys.entity.Orchard;

public interface IOrchardService extends IService<Orchard> {
    
    /**
     * 获取果园信息
     */
    Orchard getOrchardInfo();
    
    /**
     * 更新果园信息
     */
    boolean updateOrchardInfo(Orchard orchard);
}
