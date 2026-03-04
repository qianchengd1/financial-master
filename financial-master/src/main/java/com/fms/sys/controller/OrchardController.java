package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Orchard;
import com.fms.sys.service.IOrchardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/orchard")
public class OrchardController {

    @Autowired
    private IOrchardService orchardService;

    /**
     * 获取果园信息
     */
    @GetMapping
    public Result<Orchard> getOrchard() {
        QueryWrapper<Orchard> wrapper = new QueryWrapper<>();
        wrapper.last("LIMIT 1");
        Orchard orchard = orchardService.getOne(wrapper);
        return Result.success(orchard);
    }

    /**
     * 更新果园信息
     */
    @PutMapping
    public Result<String> updateOrchard(@RequestBody Orchard orchard) {
        orchard.setUpdateTime(LocalDateTime.now());
        boolean success = orchardService.updateById(orchard);
        return success ? Result.success("更新成功") : Result.fail("更新失败");
    }
}
