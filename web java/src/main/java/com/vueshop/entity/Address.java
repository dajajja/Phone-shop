package com.vueshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收货地址表
 */
@Data
@TableName("address")
public class Address {

    @TableId(value = "address_id", type = IdType.AUTO)
    private Long addressId;

    private Long userId;

    private String recipientName;

    private String phone;

    private String detailAddress;

    /** 是否默认地址（0=否，1=是） */
    private Integer isDefault;

    private LocalDateTime createTime;
}
