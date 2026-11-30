package com.campus.textbook.service;

import com.campus.textbook.entity.Category;
import com.campus.textbook.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 教材类别服务。
 */
@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    /** 全部启用类别 */
    public List<Category> listEnabled() {
        return categoryMapper.selectEnabled();
    }

    /** 按大类分组的启用类别（保持配置顺序） */
    public Map<String, List<Category>> listGroupedByType() {
        Map<String, List<Category>> grouped = new LinkedHashMap<>();
        for (Category c : categoryMapper.selectEnabled()) {
            grouped.computeIfAbsent(c.getType(), k -> new java.util.ArrayList<>()).add(c);
        }
        return grouped;
    }
}
