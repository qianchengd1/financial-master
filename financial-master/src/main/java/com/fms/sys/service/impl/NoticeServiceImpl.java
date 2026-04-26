package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fms.sys.entity.Notice;
import com.fms.sys.mapper.NoticeMapper;
import com.fms.sys.service.INoticeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhurui
 * @since 2026-03-05
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements INoticeService {

    @Override
    public Page<Notice> getNoticeList(String theme, Long pageNo, Long pageSize) {
        Page<Notice> page = new Page<>(pageNo, pageSize);
        
        // 构建查询条件
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasLength(theme)) {
            wrapper.eq(Notice::getTheme, theme);
        }
        
        this.page(page, wrapper);
        return page;
    }

    @Override
    public boolean addNotice(Notice notice, Integer userId) {
        notice.setUserId(userId);
        return this.save(notice);
    }

    @Override
    public boolean updateNotice(Notice notice) {
        return this.updateById(notice);
    }

    @Override
    public Notice getNoticeById(Integer id) {
        return this.getById(id);
    }

    @Override
    public boolean deleteNotice(Integer id) {
        return this.removeById(id);
    }
}
