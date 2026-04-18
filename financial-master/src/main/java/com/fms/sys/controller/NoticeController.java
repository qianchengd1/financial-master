package com.fms.sys.controller;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Notice;
import com.fms.sys.service.INoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author zhurui
 * @since 2026-03-05
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {
    @Autowired
    private INoticeService noticeService;

    @Autowired
    private RedisTemplate redisTemplate;

    @GetMapping("/list")
    public Result<Map<String,Object>> getNoticeList(@RequestParam(value = "theme" ,required = false) String theme,
                                                    @RequestParam(value = "pageNo") Long pageNo,
                                                    @RequestParam(value = "pageSize") Long pageSize){
        Page<Notice> page = noticeService.getNoticeList(theme, pageNo, pageSize);
        Map<String,Object> data = new HashMap<>();
        data.put("total",page.getTotal());
        data.put("rows",page.getRecords());
        return Result.success(data);
    }

    @PostMapping
    public Result<?> addNotice(@RequestBody Notice notice, @RequestHeader("X-Token") String token){
        Object obj = redisTemplate.opsForValue().get(token);
        if (obj != null) {
            com.fms.sys.entity.User user = JSON.parseObject(JSON.toJSONString(obj), com.fms.sys.entity.User.class);
            boolean success = noticeService.addNotice(notice, user.getId());
            return success ? Result.success("新增公告成功") : Result.fail("新增公告失败");
        }
        return Result.fail("用户未登录");
    }

    @PutMapping
    public Result<?> updateNotice(@RequestBody Notice notice){
        boolean success = noticeService.updateNotice(notice);
        return success ? Result.success("修改公告成功") : Result.fail("修改公告失败");
    }

    @GetMapping("/{id}")
    public  Result<Notice> getNoticeById(@PathVariable("id") Integer id){
        Notice notice = noticeService.getNoticeById(id);
        return Result.success(notice);
    }

    @DeleteMapping("/{id}")
    public  Result<Notice> deleteNoticeById(@PathVariable("id") Integer id){
        boolean success = noticeService.deleteNotice(id);
        return success ? Result.success("删除公告成功") : Result.fail("删除公告失败");
    }

}
