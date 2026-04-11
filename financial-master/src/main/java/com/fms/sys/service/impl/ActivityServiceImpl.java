package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.Activity;
import com.fms.sys.mapper.ActivityMapper;
import com.fms.sys.service.IActivityService;
import org.springframework.stereotype.Service;

@Service
public class  ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {
}
