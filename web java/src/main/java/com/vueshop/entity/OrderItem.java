package com.vueshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品明细表
 */
@Data
@TableName("order_item")
public class OrderItem {

    @TableId(value = "order_item_id", type = IdType.AUTO)
    private Long orderItemId;

    private Long orderId;

    private Long productId;

    /** 商品快照名称 */
    private String productName;

    /** 商品快照价格 */
    private BigDecimal productPrice;

    private Integer quantity;
}
