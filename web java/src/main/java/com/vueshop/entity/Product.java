package com.vueshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品信息表
 */
@Data
@TableName("product")
public class Product {

    @TableId(value = "product_id", type = IdType.AUTO)
    private Long productId;

    private String productName;

    private String description;

    private BigDecimal price;

    private Integer stock;

    private Integer categoryId;

    /** 上架状态（0=下架，1=上架） */
    private Byte status;

    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime; // 最后更新时间

    @TableField("image_url")
    private String imageUrl; // 主图文件

    @TableField("detail_images")
    private String detailImages; // 详情图片文件列表

    @TableField("specifications")
    private String specifications; // 规格参数JSON字符串
}
