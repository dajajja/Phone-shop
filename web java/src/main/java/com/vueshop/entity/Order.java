package com.vueshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单主表
 */
@Data
@TableName("orders")
public class Order {

    @TableId(value = "order_id", type = IdType.AUTO)
    private Long orderId;

    private String orderSn;

    private Long userId;

    private Long addressId;

    private BigDecimal totalAmount;

    /** 订单状态：PENDING_PAYMENT / PAID / SHIPPED / COMPLETED / CANCELLED */
    private String status;

    /** 订单留言（扩展字段） */
    private String remark;

    private LocalDateTime createTime;
}
