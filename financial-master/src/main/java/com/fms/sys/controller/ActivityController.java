package com.fms.sys.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Activity;
import com.fms.sys.service.IActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired
    private IActivityService activityService;

    /**
     * 活动列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<Activity>> list(@RequestParam(defaultValue = "1") Integer current,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) String title,
                                       @RequestParam(required = false) Integer status) {
        Page<Activity> result = activityService.getActivityList(title, status, current, size);
        return Result.success(result);
    }

    /**
     * 添加活动
     */
    @PostMapping
    public Result<String> add(@RequestBody Activity activity) {
        boolean success = activityService.addActivity(activity);
        return success ? Result.success("添加成功") : Result.fail("添加失败");
    }

    /**
     * 修改活动
     */
    @PutMapping
    public Result<String> update(@RequestBody Activity activity) {
        boolean success = activityService.updateActivity(activity);
        return success ? Result.success("修改成功") : Result.fail("修改失败");
    }

    /**
     * 删除活动
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = activityService.deleteActivity(id);
        return success ? Result.success("删除成功") : Result.fail("删除失败");
    }

    /**
     * 上架/下架
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestBody Activity activity) {
        boolean success = activityService.updateStatus(id, activity.getStatus());
        return success ? Result.success("操作成功") : Result.fail("操作失败");
    }
}
