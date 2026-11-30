package com.campus.textbook.controller;

import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.service.MessageService;
import com.campus.textbook.util.UserContext;
import com.campus.textbook.vo.MessageVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 站内消息控制器。
 */
@Controller
@RequestMapping("/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /** 消息列表 */
    @GetMapping
    public String list(@RequestParam(required = false) String type,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        Long userId = UserContext.requireUser().getId();
        PageResult<MessageVO> result = messageService.page(userId, type, page, size);
        model.addAttribute("page", result);
        model.addAttribute("type", type);
        model.addAttribute("unread", messageService.unreadCount(userId));
        model.addAttribute("baseUrl", type == null || type.isBlank() ? "/messages?" : "/messages?type=" + type);
        model.addAttribute("current", "messages");
        return "message/list";
    }

    /** 单条已读 */
    @PostMapping("/{id}/read")
    public String read(@PathVariable Long id) {
        Long userId = UserContext.requireUser().getId();
        messageService.markRead(userId, id);
        return "redirect:/messages";
    }

    /** 全部已读 */
    @PostMapping("/read-all")
    public String readAll(HttpSession session) {
        Long userId = UserContext.requireUser().getId();
        int count = messageService.markAllRead(userId);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE,
                count == 0 ? "没有未读消息" : "已将 " + count + " 条消息标记为已读");
        return "redirect:/messages";
    }
}
