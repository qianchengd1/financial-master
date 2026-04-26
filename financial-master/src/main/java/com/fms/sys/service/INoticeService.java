package com.fms.sys.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.sys.entity.Notice;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zhurui
 * @since 2026-03-05
 */
public interface INoticeService extends IService<Notice> {
    
    /**
     * 获取公告列表（分页）
     */
    Page<Notice> getNoticeList(String theme, Long pageNo, Long pageSize);
    
    /**
     * 添加公告
     */
    boolean addNotice(Notice notice, Integer userId);
    
    /**
     * 修改公告
     */
    boolean updateNotice(Notice notice);
    
    /**
     * 获取公告详情
     */
    Notice getNoticeById(Integer id);
    
    /**
     * 删除公告
     */
    boolean deleteNotice(Integer id);
}
