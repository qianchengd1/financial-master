package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Schedule;
import com.fms.sys.service.IScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired
    private IScheduleService scheduleService;

    /**
     * 预约列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<Schedule>> list(@RequestParam(defaultValue = "1") Integer current,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) String startDate,
                                       @RequestParam(required = false) String endDate,
                                       @RequestParam(required = false) Integer status) {
        Page<Schedule> page = new Page<>(current, size);
        QueryWrapper<Schedule> wrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            wrapper.between("date", startDate, endDate);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("date");
        Page<Schedule> result = scheduleService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 添加预约配置
     */
    @PostMapping
    public Result<String> add(@RequestBody Schedule schedule) {
        schedule.setCreateTime(LocalDateTime.now());
        boolean success = scheduleService.save(schedule);
        return success ? Result.success("添加成功") : Result.fail("添加失败");
    }

    /**
     * 修改预约配置
     */
    @PutMapping
    public Result<String> update(@RequestBody Schedule schedule) {
        boolean success = scheduleService.updateById(schedule);
        return success ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 设置不可预约
     */
    @PutMapping("/disable")
    public Result<String> disable(@RequestBody Schedule schedule) {
        Schedule existSchedule = scheduleService.getById(schedule.getId());
        if (existSchedule == null) {
            return Result.fail("配置不存在");
        }
        existSchedule.setStatus(0);
        boolean success = scheduleService.updateById(existSchedule);
        return success ? Result.success("设置成功") : Result.fail("设置失败");
    }

    /**
     * 删除预约配置
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = scheduleService.removeById(id);
        return success ? Result.success("删除成功") : Result.fail("删除失败");
    }
}
