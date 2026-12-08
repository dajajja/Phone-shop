package com.vueshop.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建订单请求参数（从已选中购物车商品结算）
 */
@Data
public class OrderCreateDTO {

    @NotNull(message = "收货地址不能为空")
    private Long addressId;

    /** 订单留言 */
    private String remark;
}
