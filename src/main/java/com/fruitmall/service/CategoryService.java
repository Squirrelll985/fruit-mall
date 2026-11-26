package com.fruitmall.service;

import com.fruitmall.entity.Category;
import com.fruitmall.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/** 分类的只读查询，前台导航、商品发布页下拉框都用它 */
@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public List<Category> listEnabled() {
        return categoryMapper.listEnabled();
    }

    public List<Category> listAll() {
        return categoryMapper.listAll();
    }
}
