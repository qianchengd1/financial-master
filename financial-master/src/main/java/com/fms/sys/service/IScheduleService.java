package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fms.sys.entity.Schedule;

public interface IScheduleService extends IService<Schedule> {
    
    /**
     * 获取预约列表（分页）
     */
    Page<Schedule> getScheduleList(String startDate, String endDate, Integer status, Integer current, Integer size);
    
    /**
     * 添加预约配置
     */
    boolean addSchedule(Schedule schedule);
    
    /**
     * 修改预约配置
     */
    boolean updateSchedule(Schedule schedule);
    
    /**
     * 设置不可预约
     */
    boolean disableSchedule(Long id);
    
    /**
     * 删除预约配置
     */
    boolean deleteSchedule(Long id);
}
