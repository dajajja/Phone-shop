package com.vueshop.controller;

import com.vueshop.common.Result;
import com.vueshop.dto.OrderCreateDTO;
import com.vueshop.security.SecurityUtils;
import com.vueshop.service.OrderService;
import com.vueshop.vo.OrderVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.success(orderService.create(SecurityUtils.currentUserId(), dto));
    }

    @GetMapping
    public Result<List<OrderVO>> list(@RequestParam(required = false) String status) {
        Long userId = SecurityUtils.currentUserId();
        if (status == null || status.isBlank()) {
            return Result.success(orderService.list(userId));
        }
        return Result.success(orderService.listByStatus(userId, status));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/pay")
    public Result<OrderVO> pay(@PathVariable Long id) {
        return Result.success(orderService.pay(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/ship")
    public Result<OrderVO> ship(@PathVariable Long id) {
        return Result.success(orderService.ship(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/complete")
    public Result<OrderVO> complete(@PathVariable Long id) {
        return Result.success(orderService.complete(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/cancel")
    public Result<OrderVO> cancel(@PathVariable Long id) {
        return Result.success(orderService.cancel(SecurityUtils.currentUserId(), id));
    }
}
