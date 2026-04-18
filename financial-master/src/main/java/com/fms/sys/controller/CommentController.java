package com.fms.sys.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.common.vo.Result;
import com.fms.sys.entity.Comment;
import com.fms.sys.service.ICommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private ICommentService commentService;

    /**
     * 评价列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<Comment>> list(@RequestParam(defaultValue = "1") Integer current,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) String userName,
                                       @RequestParam(required = false) Integer rating,
                                       @RequestParam(required = false) Integer status) {
        Page<Comment> result = commentService.getCommentList(userName, rating, status, current, size);
        return Result.success(result);
    }

    /**
     * 审核评价
     */
    @PutMapping("/{id}/audit")
    public Result<String> audit(@PathVariable Long id, @RequestBody Comment comment) {
        boolean success = commentService.auditComment(id, comment.getStatus());
        return success ? Result.success("审核成功") : Result.fail("审核失败");
    }

    /**
     * 回复评价
     */
    @PutMapping("/{id}/reply")
    public Result<String> reply(@PathVariable Long id, @RequestBody Comment comment) {
        boolean success = commentService.replyComment(id, comment.getReply());
        return success ? Result.success("回复成功") : Result.fail("回复失败");
    }

    /**
     * 删除评价
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = commentService.deleteComment(id);
        return success ? Result.success("删除成功") : Result.fail("删除失败");
    }
}