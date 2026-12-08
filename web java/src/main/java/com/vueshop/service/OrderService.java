package com.vueshop.service;

import com.vueshop.dto.OrderCreateDTO;
import com.vueshop.vo.OrderVO;

import java.util.List;

public interface OrderService {

    /** 从已选中购物车商品创建订单 */
    OrderVO create(Long userId, OrderCreateDTO dto);

    /** 支付：PENDING_PAYMENT -> PAID */
    OrderVO pay(Long userId, Long orderId);

    /** 发货：PAID -> SHIPPED */
    OrderVO ship(Long userId, Long orderId);

    /** 完成：SHIPPED -> COMPLETED */
    OrderVO complete(Long userId, Long orderId);

    /** 取消：PENDING_PAYMENT/PAID -> CANCELLED，并恢复库存 */
    OrderVO cancel(Long userId, Long orderId);

    /** 订单详情 */
    OrderVO detail(Long userId, Long orderId);

    /** 订单列表 */
    List<OrderVO> list(Long userId);

    /** 按状态查询订单列表 */
    List<OrderVO> listByStatus(Long userId, String status);
}
