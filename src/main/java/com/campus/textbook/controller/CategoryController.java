package com.campus.textbook.controller;

import com.campus.textbook.entity.Category;
import com.campus.textbook.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 类别接口：返回全部启用类别（JSON）。
 */
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** 全部启用类别 */
    @GetMapping
    public List<Category> list() {
        return categoryService.listEnabled();
    }
}
