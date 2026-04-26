package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fms.sys.entity.Comment;

public interface ICommentService extends IService<Comment> {
    
    /**
     * 获取评价列表（分页）
     */
    Page<Comment> getCommentList(String userName, Integer rating, Integer status, Integer current, Integer size);
    
    /**
     * 审核评价
     */
    boolean auditComment(Long id, Integer status);
    
    /**
     * 回复评价
     */
    boolean replyComment(Long id, String reply);
    
    /**
     * 删除评价
     */
    boolean deleteComment(Long id);
}
