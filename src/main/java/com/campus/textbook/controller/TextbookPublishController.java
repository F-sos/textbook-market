package com.campus.textbook.controller;

import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.common.Result;
import com.campus.textbook.dto.TextbookPublishDTO;
import com.campus.textbook.dto.TextbookQueryDTO;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.service.CategoryService;
import com.campus.textbook.service.TextbookManageService;
import com.campus.textbook.service.TextbookService;
import com.campus.textbook.util.UserContext;
import com.campus.textbook.vo.TextbookListVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 教材发布/编辑/上下架控制器。
 */
@Controller
@RequestMapping("/books")
public class TextbookPublishController {

    private final TextbookManageService textbookManageService;
    private final CategoryService categoryService;
    private final TextbookService textbookService;

    public TextbookPublishController(TextbookManageService textbookManageService,
                                     CategoryService categoryService,
                                     TextbookService textbookService) {
        this.textbookManageService = textbookManageService;
        this.categoryService = categoryService;
        this.textbookService = textbookService;
    }

    /** 发布页 */
    @GetMapping("/publish")
    public String publishPage(Model model) {
        UserContext.requireUser();
        model.addAttribute("form", new TextbookPublishDTO());
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("current", "publish");
        return "book/publish";
    }

    /** 提交发布 */
    @PostMapping("/publish")
    public String doPublish(@Valid @ModelAttribute("form") TextbookPublishDTO form,
                            BindingResult bindingResult,
                            HttpSession session,
                            Model model) {
        UserContext.requireUser();
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.listEnabled());
            model.addAttribute("current", "publish");
            return "book/publish";
        }
        Long sellerId = UserContext.getUserId();
        Long id = textbookManageService.publish(sellerId, form);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "教材发布成功，等待管理员审核后即可展示");
        return "redirect:/books/" + id;
    }

    /** 编辑页 */
    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Long id, Model model) {
        Long userId = UserContext.requireUser().getId();
        Textbook textbook = textbookService.getEntityById(id);
        if (textbook == null || !userId.equals(textbook.getSellerId())) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "只能编辑自己发布的教材");
        }

        TextbookPublishDTO form = new TextbookPublishDTO();
        form.setId(textbook.getId());
        form.setCategoryId(textbook.getCategoryId());
        form.setTitle(textbook.getTitle());
        form.setIsbn(textbook.getIsbn());
        form.setAuthor(textbook.getAuthor());
        form.setPublisher(textbook.getPublisher());
        form.setEdition(textbook.getEdition());
        form.setCourseName(textbook.getCourseName());
        form.setCollege(textbook.getCollege());
        form.setPrice(textbook.getPrice());
        form.setOriginalPrice(textbook.getOriginalPrice());
        form.setConditionLevel(textbook.getConditionLevel());
        form.setConditionDesc(textbook.getConditionDesc());
        form.setDescription(textbook.getDescription());
        form.setTradeMethod(textbook.getTradeMethod());
        form.setTradePlace(textbook.getTradePlace());
        form.setContact(textbook.getContact());
        form.setStock(textbook.getStock());

        model.addAttribute("form", form);
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("current", "publish");
        model.addAttribute("editMode", true);
        return "book/publish";
    }

    /** 提交编辑 */
    @PostMapping("/{id}/edit")
    public String doEdit(@PathVariable Long id,
                         @Valid @ModelAttribute("form") TextbookPublishDTO form,
                         BindingResult bindingResult,
                         HttpSession session,
                         Model model) {
        UserContext.requireUser();
        if (bindingResult.hasErrors()) {
            form.setId(id);
            model.addAttribute("categories", categoryService.listEnabled());
            model.addAttribute("current", "publish");
            model.addAttribute("editMode", true);
            return "book/publish";
        }
        Long userId = UserContext.getUserId();
        form.setId(id);
        textbookManageService.update(userId, form);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "教材已更新，重新提交审核");
        return "redirect:/books/" + id;
    }

    /** 上下架 */
    @GetMapping("/{id}/shelf")
    public String shelf(@PathVariable Long id, HttpSession session) {
        Long userId = UserContext.requireUser().getId();
        textbookManageService.toggleShelf(userId, id);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "操作成功");
        return "redirect:/user/my-books";
    }

    /** 删除 */
    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        Long userId = UserContext.requireUser().getId();
        textbookManageService.delete(userId, id);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "删除成功");
        return "redirect:/user/my-books";
    }

    /** 我的发布 */
    @GetMapping("/my")
    public String myList(@ModelAttribute("query") TextbookQueryDTO query,
                         Model model) {
        Long userId = UserContext.requireUser().getId();
        com.campus.textbook.common.PageResult<TextbookListVO> result =
                textbookManageService.myList(userId, query);
        model.addAttribute("page", result);
        model.addAttribute("baseUrl", "/books/my");
        model.addAttribute("current", "mybooks");
        return "book/my";
    }
}
