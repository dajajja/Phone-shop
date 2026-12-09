package com.vueshop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vueshop.entity.OrderItem;
import com.vueshop.mapper.OrderItemMapper;
import com.vueshop.service.IOrderItemService;
import org.springframework.stereotype.Service;

@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements IOrderItemService {
}
