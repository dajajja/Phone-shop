package com.vueshop.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 订单状态机单元测试（纯逻辑，不依赖 Spring / 数据库）。
 */
class OrderStatusTest {

    @Test
    void pendingPaymentCanTransitToPaidOrCancelled() {
        assertTrue(OrderStatus.PAID.canTransitFrom(OrderStatus.PENDING_PAYMENT));
        assertTrue(OrderStatus.CANCELLED.canTransitFrom(OrderStatus.PENDING_PAYMENT));
        assertFalse(OrderStatus.SHIPPED.canTransitFrom(OrderStatus.PENDING_PAYMENT));
        assertFalse(OrderStatus.COMPLETED.canTransitFrom(OrderStatus.PENDING_PAYMENT));
    }

    @Test
    void paidCanTransitToShippedOrCancelled() {
        assertTrue(OrderStatus.SHIPPED.canTransitFrom(OrderStatus.PAID));
        assertTrue(OrderStatus.CANCELLED.canTransitFrom(OrderStatus.PAID));
        assertFalse(OrderStatus.COMPLETED.canTransitFrom(OrderStatus.PAID));
    }

    @Test
    void shippedCanTransitToCompletedOnly() {
        assertTrue(OrderStatus.COMPLETED.canTransitFrom(OrderStatus.SHIPPED));
        assertFalse(OrderStatus.CANCELLED.canTransitFrom(OrderStatus.SHIPPED));
    }

    @Test
    void terminalStatesCannotTransit() {
        assertFalse(OrderStatus.PAID.canTransitFrom(OrderStatus.COMPLETED));
        assertFalse(OrderStatus.PAID.canTransitFrom(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.CANCELLED.canTransitFrom(OrderStatus.COMPLETED));
    }
}
