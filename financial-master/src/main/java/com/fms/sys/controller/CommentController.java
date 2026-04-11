package com.fms.sys.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Comment;
import com.fms.sys.entity.PickingOrder;
import com.fms.sys.entity.User;
import com.fms.sys.service.ICommentService;
import com.fms.sys.service.IPickingOrderService;
import com.fms.sys.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private ICommentService commentService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IPickingOrderService orderService;

    /**
     * 评价列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<Comment>> list(@RequestParam(defaultValue = "1") Integer current,
                                      @RequestParam(defaultValue = "10") Integer size,
                                      @RequestParam(required = false) String userName,
                                      @RequestParam(required = false) Integer rating,
                                      @RequestParam(required = false) Integer status) {
        Page<Comment> page = new Page<>(current, size);
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        
        // 根据用户名模糊匹配 - 需要关联用户表查询
        if (userName != null && !userName.trim().isEmpty()) {
            // 先查询匹配用户名的用户ID列表
            QueryWrapper<User> userWrapper = new QueryWrapper<>();
            userWrapper.like("username", userName);
            java.util.List<User> users = userService.list(userWrapper);
            if (users.isEmpty()) {
                // 没有匹配的用户，返回空结果
                return Result.success(page);
            }
            java.util.List<Integer> userIds = users.stream()
                .map(User::getId)
                .collect(java.util.stream.Collectors.toList());
            wrapper.in("user_id", userIds);
        }
        
        if (rating != null) {
            wrapper.eq("rating", rating);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Comment> result = commentService.page(page, wrapper);
        
        // 填充用户名和订单号
        for (Comment comment : result.getRecords()) {
            // 获取用户名
            if (comment.getUserId() != null) {
                User user = userService.getById(comment.getUserId());
                if (user != null) {
                    comment.setUserName(user.getUsername());
                }
            }
            // 获取订单号
            if (comment.getOrderId() != null) {
                PickingOrder order = orderService.getById(comment.getOrderId());
                if (order != null) {
                    comment.setOrderNo(order.getOrderNo());
                }
            }
        }
        
        return Result.success(result);
    }

    /**
     * 审核评价
     */
    @PutMapping("/{id}/audit")
    public Result<String> audit(@PathVariable Long id, @RequestBody Comment comment) {
        Comment existComment = commentService.getById(id);
        if (existComment == null) {
            return Result.fail("评价不存在");
        }
        // 状态 0-待审核 1-已通过 2-已拒绝
        if (existComment.getStatus() != 0) {
            return Result.fail("评价状态不正确");
        }
        existComment.setStatus(comment.getStatus());
        existComment.setUpdateTime(LocalDateTime.now());
        boolean success = commentService.updateById(existComment);
        return success ? Result.success("审核成功") : Result.fail("审核失败");
    }

    /**
     * 回复评价
     */
    @PutMapping("/{id}/reply")
    public Result<String> reply(@PathVariable Long id, @RequestBody Comment comment) {
        Comment existComment = commentService.getById(id);
        if (existComment == null) {
            return Result.fail("评价不存在");
        }
        existComment.setReply(comment.getReply());
        existComment.setReplyTime(LocalDateTime.now());
        existComment.setUpdateTime(LocalDateTime.now());
        boolean success = commentService.updateById(existComment);
        return success ? Result.success("回复成功") : Result.fail("回复失败");
    }

    /**
     * 删除评价
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = commentService.removeById(id);
        return success ? Result.success("删除成功") : Result.fail("删除失败");
    }
}