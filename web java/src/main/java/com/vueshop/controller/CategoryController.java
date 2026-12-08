package com.vueshop.controller;

import com.vueshop.common.Result;
import com.vueshop.dto.CategoryDTO;
import com.vueshop.entity.Category;
import com.vueshop.service.ICategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    private final ICategoryService categoryService;

    public CategoryController(ICategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** 获取分类树 */
    @GetMapping("/tree")
    public Result<List<CategoryDTO>> getCategoryTree() {
        List<CategoryDTO> categoryTree = categoryService.getCategoryTree();
        return Result.success(categoryTree);
    }

    /** 获取所有一级分类 */
    @GetMapping("/top")
    public Result<List<Category>> getTopLevelCategories() {
        List<Category> topCategories = categoryService.getTopLevelCategories();
        return Result.success(topCategories);
    }

    /** 根据父ID获取分类列表...本案例没有使用到二级分类，供大家参考 */
    @GetMapping("/parent/{parentId}")
    public Result<List<Category>> getCategoriesByParentId(@PathVariable Integer parentId) {
        List<Category> categories = categoryService.getCategoriesByParentId(parentId);
        return Result.success(categories);
    }
}
