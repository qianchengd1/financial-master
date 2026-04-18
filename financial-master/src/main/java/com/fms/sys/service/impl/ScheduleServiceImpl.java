package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Schedule;
import com.fms.sys.mapper.ScheduleMapper;
import com.fms.sys.service.IScheduleService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ScheduleServiceImpl extends ServiceImpl<ScheduleMapper, Schedule> implements IScheduleService {

    @Override
    public Page<Schedule> getScheduleList(String startDate, String endDate, Integer status, Integer current, Integer size) {
        Page<Schedule> page = new Page<>(current, size);
        
        // 构建查询条件
        QueryWrapper<Schedule> wrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            wrapper.between("date", startDate, endDate);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("date");
        
        this.page(page, wrapper);
        return page;
    }

    @Override
    public boolean addSchedule(Schedule schedule) {
        schedule.setCreateTime(LocalDateTime.now());
        return this.save(schedule);
    }

    @Override
    public boolean updateSchedule(Schedule schedule) {
        return this.updateById(schedule);
    }

    @Override
    public boolean disableSchedule(Long id) {
        Schedule existSchedule = this.getById(id);
        if (existSchedule == null) {
            return false;
        }
        existSchedule.setStatus(0);
        return this.updateById(existSchedule);
    }

    @Override
    public boolean deleteSchedule(Long id) {
        return this.removeById(id);
    }
}
