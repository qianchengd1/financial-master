package com.fms.sys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fms.sys.entity.PickingOrder;
import com.fms.sys.mapper.PickingOrderMapper;
import com.fms.sys.service.IPickingOrderService;
import org.springframework.stereotype.Service;

@Service
public class PickingOrderServiceImpl extends ServiceImpl<PickingOrderMapper, PickingOrder> implements IPickingOrderService {
}
