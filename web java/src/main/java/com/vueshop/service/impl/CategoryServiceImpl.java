package com.vueshop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vueshop.dto.CategoryDTO;
import com.vueshop.entity.Category;
import com.vueshop.mapper.CategoryMapper;
import com.vueshop.service.ICategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements ICategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryDTO> getCategoryTree() {
        // 获取所有启用的分类
        List<Category> allCategories = categoryMapper.selectAllEnabled();
        // 构建树形结构
        return buildCategoryTree(allCategories, 0);
    }

    @Override
    public List<Category> getCategoriesByParentId(Integer parentId) {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id", parentId)
                .eq("status", 1)
                .orderByAsc("sort_order");
        return categoryMapper.selectList(queryWrapper);
    }

    @Override
    public List<Category> getTopLevelCategories() {
        return getCategoriesByParentId(0);
    }

    /**
     * 递归构建分类树
     */
    private List<CategoryDTO> buildCategoryTree(List<Category> categories, Integer parentId) {
        List<CategoryDTO> result = new ArrayList<>();
        // 过滤出当前层级的分类
        List<Category> currentLevel = categories.stream()
                .filter(c -> c.getParentId().equals(parentId))
                .collect(Collectors.toList());
        // 转换为DTO并递归处理子分类
        for (Category category : currentLevel) {
            CategoryDTO dto = convertToDTO(category);
            dto.setChildren(buildCategoryTree(categories, category.getCategoryId()));
            result.add(dto);
        }
        return result;
    }

    /**
     * 将Category实体转换为CategoryDTO
     */
    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setCategoryId(category.getCategoryId());
        dto.setCategoryName(category.getCategoryName());
        dto.setParentId(category.getParentId());
        dto.setSortOrder(category.getSortOrder() == null ? null : category.getSortOrder().shortValue());
        dto.setIcon(category.getIcon());
        return dto;
    }
}
