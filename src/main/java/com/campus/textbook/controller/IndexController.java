package com.campus.textbook.controller;

import com.campus.textbook.service.CategoryService;
import com.campus.textbook.service.TextbookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页与通用页面控制器。
 */
@Controller
public class IndexController {

    private final TextbookService textbookService;
    private final CategoryService categoryService;

    public IndexController(TextbookService textbookService, CategoryService categoryService) {
        this.textbookService = textbookService;
        this.categoryService = categoryService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("latest", textbookService.listLatest(8));
        model.addAttribute("hot", textbookService.listHot(4));
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("current", "index");
        return "index/index";
    }

    /** 无权限页面 */
    @GetMapping("/403")
    public String forbidden() {
        return "common/403";
    }
}
