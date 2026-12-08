package com.vueshop.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类树节点
 */
@Data
public class CategoryVO {

    private Integer categoryId;
    private String categoryName;
    private Integer parentId;
    private Integer sortOrder;

    private List<CategoryVO> children = new ArrayList<>();
}
