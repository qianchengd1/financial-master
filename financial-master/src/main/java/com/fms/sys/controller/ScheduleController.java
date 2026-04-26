package com.fms.sys.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Schedule;
import com.fms.sys.service.IScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
        Page<Schedule> result = scheduleService.getScheduleList(startDate, endDate, status, current, size);
        return Result.success(result);
    }

    /**
     * 添加预约配置
     */
    @PostMapping
    public Result<String> add(@RequestBody Schedule schedule) {
        boolean success = scheduleService.addSchedule(schedule);
        return success ? Result.success("添加成功") : Result.fail("添加失败");
    }

    /**
     * 修改预约配置
     */
    @PutMapping
    public Result<String> update(@RequestBody Schedule schedule) {
        boolean success = scheduleService.updateSchedule(schedule);
        return success ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 设置不可预约
     */
    @PutMapping("/disable")
    public Result<String> disable(@RequestBody Schedule schedule) {
        boolean success = scheduleService.disableSchedule(schedule.getId());
        return success ? Result.success("设置成功") : Result.fail("设置失败");
    }

    /**
     * 删除预约配置
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = scheduleService.deleteSchedule(id);
        return success ? Result.success("删除成功") : Result.fail("删除失败");
    }
}
