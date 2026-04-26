package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Activity;
import com.fms.sys.mapper.ActivityMapper;
import com.fms.sys.service.IActivityService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {

    @Override
    public Page<Activity> getActivityList(String title, Integer status, Integer current, Integer size) {
        Page<Activity> page = new Page<>(current, size);
        
        // 构建查询条件
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getDeleted, 0);
        if (title != null && !title.trim().isEmpty()) {
            wrapper.like(Activity::getTitle, title);
        }
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }
        wrapper.orderByDesc(Activity::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public boolean addActivity(Activity activity) {
        activity.setCreateTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        activity.setDeleted(0);
        return this.save(activity);
    }

    @Override
    public boolean updateActivity(Activity activity) {
        activity.setUpdateTime(LocalDateTime.now());
        return this.updateById(activity);
    }

    @Override
    public boolean deleteActivity(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Activity existActivity = this.getById(id);
        if (existActivity == null) {
            return false;
        }
        existActivity.setStatus(status);
        existActivity.setUpdateTime(LocalDateTime.now());
        return this.updateById(existActivity);
    }
}
