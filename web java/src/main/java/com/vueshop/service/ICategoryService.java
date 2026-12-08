package com.vueshop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vueshop.dto.CategoryDTO;
import com.vueshop.entity.Category;

import java.util.List;

public interface ICategoryService extends IService<Category> {

    /**
     * 获取所有启用的分类（树形结构）
     */
    List<CategoryDTO> getCategoryTree();

    /**
     * 根据父ID获取分类列表
     */
    List<Category> getCategoriesByParentId(Integer parentId);

    /**
     * 获取所有一级分类
     */
    List<Category> getTopLevelCategories();
}
