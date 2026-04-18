package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fms.sys.entity.Activity;

public interface IActivityService extends IService<Activity> {
    
    /**
     * 获取活动列表（分页）
     */
    Page<Activity> getActivityList(String title, Integer status, Integer current, Integer size);
    
    /**
     * 添加活动
     */
    boolean addActivity(Activity activity);
    
    /**
     * 修改活动
     */
    boolean updateActivity(Activity activity);
    
    /**
     * 删除活动
     */
    boolean deleteActivity(Long id);
    
    /**
     * 更新活动状态（上架/下架）
     */
    boolean updateStatus(Long id, Integer status);
}
