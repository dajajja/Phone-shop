package com.vueshop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vueshop.common.Result;
import com.vueshop.dto.OrderCreateRequest;
import com.vueshop.dto.OrderDTO;
import com.vueshop.entity.Order;
import com.vueshop.entity.User;
import com.vueshop.service.IOrderService;
import com.vueshop.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final IOrderService orderService;
    private final UserService userService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getOne(new QueryWrapper<User>().eq("username", username));
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user.getUserId();
    }

    @PostMapping("/create")
    public Result<OrderDTO> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        try {
            Long userId = getCurrentUserId();
            OrderDTO order = orderService.createOrder(userId, request);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error("创建订单失败: " + e.getMessage());
        }
    }

    @PostMapping("/buyNow")
    public Result<OrderDTO> buyNow(@Valid @RequestBody OrderCreateRequest request) {
        try {
            Long userId = getCurrentUserId();
            OrderDTO order = orderService.buyNow(userId, request);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error("立即购买失败: " + e.getMessage());
        }
    }

    @GetMapping("/detail/{orderId}")
    public Result<OrderDTO> getOrderDetail(@PathVariable Long orderId) {
        try {
            Long userId = getCurrentUserId();
            OrderDTO order = orderService.getOrderDetail(orderId, userId);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error("获取订单详情失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<Page<OrderDTO>> getOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        try {
            Long userId = getCurrentUserId();
            Page<Order> pageParam = new Page<>(page, size);
            Page<OrderDTO> orders = orderService.getUserOrders(pageParam, userId, status);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error("获取订单列表失败: " + e.getMessage());
        }
    }

    @PutMapping("/cancel/{orderId}")
    public Result<Boolean> cancelOrder(@PathVariable Long orderId) {
        try {
            Long userId = getCurrentUserId();
            boolean result = orderService.cancelOrder(orderId, userId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("取消订单失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{orderId}")
    public Result<Boolean> deleteOrder(@PathVariable Long orderId) {
        try {
            Long userId = getCurrentUserId();
            boolean result = orderService.deleteOrder(orderId, userId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("删除订单失败: " + e.getMessage());
        }
    }
}
