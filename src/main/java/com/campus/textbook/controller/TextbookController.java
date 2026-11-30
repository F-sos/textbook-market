package com.campus.textbook.controller;

import com.campus.textbook.common.PageResult;
import com.campus.textbook.dto.TextbookQueryDTO;
import com.campus.textbook.entity.Category;
import com.campus.textbook.service.CategoryService;
import com.campus.textbook.service.FavoriteService;
import com.campus.textbook.service.TextbookService;
import com.campus.textbook.util.UserContext;
import com.campus.textbook.vo.TextbookDetailVO;
import com.campus.textbook.vo.TextbookListVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 教材前台控制器：列表、详情。
 */
@Controller
@RequestMapping("/books")
public class TextbookController {

    private final TextbookService textbookService;
    private final CategoryService categoryService;
    private final FavoriteService favoriteService;

    public TextbookController(TextbookService textbookService, CategoryService categoryService,
                              FavoriteService favoriteService) {
        this.textbookService = textbookService;
        this.categoryService = categoryService;
        this.favoriteService = favoriteService;
    }

    /** 教材广场：列表 + 筛选 + 排序 + 分页 */
    @GetMapping({"", "/"})
    public String list(@ModelAttribute("query") TextbookQueryDTO query, Model model) {
        // 前台只展示审核通过的教材
        query.setAuditStatus("APPROVED");

        PageResult<TextbookListVO> result = textbookService.pageQuery(query);

        model.addAttribute("page", result);
        model.addAttribute("baseUrl", buildBaseUrl(query));
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("current", "books");
        return "book/list";
    }

    /** 教材详情 */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Long viewerId = UserContext.getUserId();
        boolean isAdmin = UserContext.isAdmin();

        TextbookDetailVO detail = textbookService.getDetail(id, viewerId, isAdmin);
        textbookService.incrementView(id);

        model.addAttribute("detail", detail);
        model.addAttribute("favorited", favoriteService.isFavorited(viewerId, id));
        model.addAttribute("current", "books");
        return "book/detail";
    }

    /** 全部启用类别（供筛选下拉，JSON） */
    @GetMapping("/categories")
    public java.util.List<Category> categories() {
        return categoryService.listEnabled();
    }

    /**
     * 构造分页 / 排序链接的基地址（保留全部筛选条件，不含 page、sort）。
     *
     * <p>分页与排序都用它拼 URL，保证筛选条件不会在翻页时丢失。</p>
     */
    private String buildBaseUrl(TextbookQueryDTO q) {
        StringBuilder sb = new StringBuilder("/books?");
        appendParam(sb, "keyword", q.getKeywordTrimmed());
        appendParam(sb, "categoryId", q.getCategoryId());
        appendParam(sb, "college", q.getCollege());
        appendParam(sb, "courseName", q.getCourseName());
        appendParam(sb, "minPrice", q.getMinPrice());
        appendParam(sb, "maxPrice", q.getMaxPrice());
        appendParam(sb, "conditionLevel", q.getConditionLevel());
        appendParam(sb, "tradeMethod", q.getTradeMethod());
        if (q.getSort() != null && !"latest".equals(q.getSort())) {
            appendParam(sb, "sort", q.getSort());
        }
        // 去掉结尾多余的 &
        if (sb.charAt(sb.length() - 1) == '&') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    /** 追加一个非空参数 */
    private void appendParam(StringBuilder sb, String name, Object value) {
        if (value == null) {
            return;
        }
        String text = value.toString().trim();
        if (text.isEmpty()) {
            return;
        }
        sb.append(name).append('=')
          .append(java.net.URLEncoder.encode(text, java.nio.charset.StandardCharsets.UTF_8))
          .append('&');
    }
}
