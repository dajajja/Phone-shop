package com.vueshop.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderVO {

    private Long orderId;
    private String orderSn;
    private Long addressId;
    private BigDecimal totalAmount;
    private String status;
    private String remark;
    private LocalDateTime createTime;

    private List<OrderItemVO> items;
}
