package com.vueshop.enums;

/**
 * 订单状态机。
 *
 * <p>合法流转：</p>
 * <pre>
 * PENDING_PAYMENT -> PAID | CANCELLED
 * PAID            -> SHIPPED | CANCELLED
 * SHIPPED         -> COMPLETED
 * COMPLETED       -> （终态）
 * CANCELLED       -> （终态）
 * </pre>
 */
public enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    SHIPPED,
    COMPLETED,
    CANCELLED;

    /** 判断能否从 from 状态流转到当前状态 */
    public boolean canTransitFrom(OrderStatus from) {
        return switch (this) {
            case PAID -> from == PENDING_PAYMENT;
            case SHIPPED -> from == PAID;
            case COMPLETED -> from == SHIPPED;
            case CANCELLED -> from == PENDING_PAYMENT || from == PAID;
            case PENDING_PAYMENT -> false;
        };
    }
}
