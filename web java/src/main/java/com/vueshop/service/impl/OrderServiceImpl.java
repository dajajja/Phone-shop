package com.vueshop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vueshop.common.BusinessException;
import com.vueshop.dto.CartDTO;
import com.vueshop.dto.OrderCreateDTO;
import com.vueshop.entity.Address;
import com.vueshop.entity.Order;
import com.vueshop.entity.OrderItem;
import com.vueshop.entity.Product;
import com.vueshop.enums.OrderStatus;
import com.vueshop.mapper.AddressMapper;
import com.vueshop.mapper.OrderItemMapper;
import com.vueshop.mapper.OrderMapper;
import com.vueshop.mapper.ProductMapper;
import com.vueshop.service.ICartService;
import com.vueshop.service.OrderService;
import com.vueshop.vo.OrderItemVO;
import com.vueshop.vo.OrderVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final AddressMapper addressMapper;
    private final ProductMapper productMapper;
    private final ICartService cartService;

    public OrderServiceImpl(OrderMapper orderMapper,
                            OrderItemMapper orderItemMapper,
                            AddressMapper addressMapper,
                            ProductMapper productMapper,
                            ICartService cartService) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.addressMapper = addressMapper;
        this.productMapper = productMapper;
        this.cartService = cartService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(Long userId, OrderCreateDTO dto) {
        Address address = addressMapper.selectById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        List<CartDTO> selected = cartService.getCartList(userId).stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsSelected()))
                .collect(Collectors.toList());
        if (selected.isEmpty()) {
            throw new BusinessException("请先选择要结算的商品");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartDTO item : selected) {
            total = total.add(item.getSubtotal());
        }

        // 校验并扣减库存
        for (CartDTO item : selected) {
            int affected = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                    .eq(Product::getProductId, item.getProductId())
                    .eq(Product::getStatus, 1)
                    .ge(Product::getStock, item.getQuantity())
                    .setSql("stock = stock - " + item.getQuantity()));
            if (affected <= 0) {
                throw new BusinessException("商品库存不足：" + item.getProductName());
            }
        }

        Order order = new Order();
        order.setOrderSn(generateOrderSn());
        order.setUserId(userId);
        order.setAddressId(dto.getAddressId());
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PENDING_PAYMENT.name());
        order.setRemark(dto.getRemark());
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        for (CartDTO item : selected) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getOrderId());
            orderItem.setProductId(item.getProductId());
            orderItem.setProductName(item.getProductName());
            orderItem.setProductPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItemMapper.insert(orderItem);
        }

        // 下单后移除已结算的购物车项
        for (CartDTO item : selected) {
            cartService.removeFromCart(userId, item.getCartItemId());
        }
        return toVO(order);
    }

    @Override
    public OrderVO pay(Long userId, Long orderId) {
        Order order = getOwnedOrder(userId, orderId);
        transition(order, OrderStatus.PAID);
        return toVO(order);
    }

    @Override
    public OrderVO ship(Long userId, Long orderId) {
        Order order = getOwnedOrder(userId, orderId);
        transition(order, OrderStatus.SHIPPED);
        return toVO(order);
    }

    @Override
    public OrderVO complete(Long userId, Long orderId) {
        Order order = getOwnedOrder(userId, orderId);
        transition(order, OrderStatus.COMPLETED);
        return toVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO cancel(Long userId, Long orderId) {
        Order order = getOwnedOrder(userId, orderId);
        OrderStatus current = OrderStatus.valueOf(order.getStatus());
        if (current != OrderStatus.PENDING_PAYMENT && current != OrderStatus.PAID) {
            throw new BusinessException("当前状态不可取消");
        }
        order.setStatus(OrderStatus.CANCELLED.name());
        orderMapper.updateById(order);

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            productMapper.update(null, new LambdaUpdateWrapper<Product>()
                    .eq(Product::getProductId, item.getProductId())
                    .setSql("stock = stock + " + item.getQuantity()));
        }
        return toVO(order);
    }

    @Override
    public OrderVO detail(Long userId, Long orderId) {
        return toVO(getOwnedOrder(userId, orderId));
    }

    @Override
    public List<OrderVO> list(Long userId) {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime));
        return orders.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<OrderVO> listByStatus(Long userId, String status) {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getStatus, status)
                .orderByDesc(Order::getCreateTime));
        return orders.stream().map(this::toVO).collect(Collectors.toList());
    }

    private void transition(Order order, OrderStatus target) {
        OrderStatus current = OrderStatus.valueOf(order.getStatus());
        if (!target.canTransitFrom(current)) {
            throw new BusinessException("订单状态不允许该操作");
        }
        order.setStatus(target.name());
        orderMapper.updateById(order);
    }

    private Order getOwnedOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private OrderVO toVO(Order order) {
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getOrderId()));

        List<OrderItemVO> itemVOs = items.stream().map(i -> OrderItemVO.builder()
                .orderItemId(i.getOrderItemId())
                .productId(i.getProductId())
                .productName(i.getProductName())
                .productPrice(i.getProductPrice())
                .quantity(i.getQuantity())
                .build()).collect(Collectors.toList());

        return OrderVO.builder()
                .orderId(order.getOrderId())
                .orderSn(order.getOrderSn())
                .addressId(order.getAddressId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .remark(order.getRemark())
                .createTime(order.getCreateTime())
                .items(itemVOs)
                .build();
    }

    private String generateOrderSn() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
