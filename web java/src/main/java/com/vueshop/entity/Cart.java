package com.vueshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 购物车信息表
 */
@Data
@TableName("cart")
public class Cart {

    @TableId(value = "cart_item_id", type = IdType.AUTO)
    private Long cartItemId;

    private Long userId;

    private Long productId;

    private Integer quantity;

    /** 是否选中（false=未选，true=选中） */
    private Boolean isSelected;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
