package com.vueshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vueshop.entity.Category;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CategoryMapper extends BaseMapper<Category> {
    @Select("SELECT * FROM category WHERE status = 1 ORDER BY sort_order ASC")
    List<Category> selectAllEnabled();
}
