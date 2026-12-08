package com.vueshop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 商品分类表
 */
@Data
@TableName("category")
public class Category {

    @TableId(value = "category_id", type = IdType.AUTO)
    private Integer categoryId;

    private String categoryName;

    /** 父分类 ID，0 表示顶级分类 */
    private Integer parentId;

    private Integer sortOrder;

    /** 分类图标 */
    private String icon;

    /** 状态：0-禁用，1-启用 */
    private Short status;
}
