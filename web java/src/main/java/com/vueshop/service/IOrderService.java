package com.vueshop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vueshop.dto.OrderCreateRequest;
import com.vueshop.dto.OrderDTO;
import com.vueshop.entity.Order;

public interface IOrderService extends IService<Order> {

    /** 创建订单 */
    OrderDTO createOrder(Long userId, OrderCreateRequest request);

    /** 获取订单详情 */
    OrderDTO getOrderDetail(Long orderId, Long userId);

    /** 获取用户订单列表 */
    Page<OrderDTO> getUserOrders(Page<Order> page, Long userId, String status);

    /** 取消订单 */
    boolean cancelOrder(Long orderId, Long userId);

    /** 删除订单 */
    boolean deleteOrder(Long orderId, Long userId);

    /** 立即购买（不经过购物车） */
    OrderDTO buyNow(Long userId, OrderCreateRequest request);
}
