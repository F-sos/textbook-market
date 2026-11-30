package com.campus.textbook.controller;

import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.Result;
import com.campus.textbook.service.FavoriteService;
import com.campus.textbook.util.UserContext;
import com.campus.textbook.vo.FavoriteVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 收藏控制器。
 */
@Controller
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    /** 我的收藏 */
    @GetMapping("/favorites")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "12") int size,
                       Model model) {
        Long userId = UserContext.requireUser().getId();
        PageResult<FavoriteVO> result = favoriteService.page(userId, page, size);
        model.addAttribute("page", result);
        model.addAttribute("baseUrl", "/favorites?");
        model.addAttribute("current", "favorites");
        return "favorite/list";
    }

    /** AJAX 切换收藏 */
    @PostMapping("/favorites/{textbookId}/toggle")
    @ResponseBody
    public Result<Boolean> toggle(@PathVariable Long textbookId) {
        Long userId = UserContext.requireUser().getId();
        boolean favorited = favoriteService.toggle(userId, textbookId);
        return Result.ok(favorited ? "已加入收藏" : "已取消收藏", favorited);
    }

    /** 收藏列表中的取消收藏 */
    @PostMapping("/favorites/{textbookId}/remove")
    public String remove(@PathVariable Long textbookId, HttpSession session) {
        Long userId = UserContext.requireUser().getId();
        favoriteService.toggle(userId, textbookId);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "已取消收藏");
        return "redirect:/favorites";
    }

    /** 兼容教材详情的“收藏”链接 */
    @GetMapping("/books/{textbookId}/favorite")
    public String toggleAndBack(@PathVariable Long textbookId, HttpSession session) {
        Long userId = UserContext.requireUser().getId();
        boolean favorited = favoriteService.toggle(userId, textbookId);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, favorited ? "已加入收藏" : "已取消收藏");
        return "redirect:/books/" + textbookId;
    }
}
