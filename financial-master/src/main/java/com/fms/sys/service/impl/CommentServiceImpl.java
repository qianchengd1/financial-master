package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Comment;
import com.fms.sys.entity.PickingOrder;
import com.fms.sys.entity.User;
import com.fms.sys.mapper.CommentMapper;
import com.fms.sys.service.ICommentService;
import com.fms.sys.service.IPickingOrderService;
import com.fms.sys.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Autowired
    private IUserService userService;
    
    @Autowired
    private IPickingOrderService orderService;

    @Override
    public Page<Comment> getCommentList(String userName, Integer rating, Integer status, Integer current, Integer size) {
        Page<Comment> page = new Page<>(current, size);
        
        // 构建查询条件
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getDeleted, 0);
        
        // 根据用户名模糊匹配 - 需要关联用户表查询
        if (userName != null && !userName.trim().isEmpty()) {
            // 先查询匹配用户名的用户ID列表
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(User::getUsername, userName);
            List<User> users = userService.list(userWrapper);
            if (users.isEmpty()) {
                // 没有匹配的用户，返回空结果
                return page;
            }
            List<Integer> userIds = users.stream()
                .map(User::getId)
                .collect(Collectors.toList());
            wrapper.in(Comment::getUserId, userIds);
        }
        
        if (rating != null) {
            wrapper.eq(Comment::getRating, rating);
        }
        // 只返回已通过的评论（status=1）
        wrapper.eq(Comment::getStatus, 1);
        wrapper.orderByDesc(Comment::getCreateTime);
        
        Page<Comment> result = this.page(page, wrapper);
        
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
        
        return result;
    }

    @Override
    public boolean auditComment(Long id, Integer status) {
        Comment existComment = this.getById(id);
        if (existComment == null) {
            return false;
        }
        // 状态 0-待审核 1-已通过 2-已拒绝
        if (existComment.getStatus() != 0) {
            return false;
        }
        existComment.setStatus(status);
        existComment.setUpdateTime(LocalDateTime.now());
        return this.updateById(existComment);
    }

    @Override
    public boolean replyComment(Long id, String reply) {
        Comment existComment = this.getById(id);
        if (existComment == null) {
            return false;
        }
        existComment.setReply(reply);
        existComment.setReplyTime(LocalDateTime.now());
        existComment.setUpdateTime(LocalDateTime.now());
        return this.updateById(existComment);
    }

    @Override
    public boolean deleteComment(Long id) {
        return this.removeById(id);
    }
}
