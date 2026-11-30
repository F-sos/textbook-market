package com.campus.textbook.common;

import com.campus.textbook.service.MessageService;
import com.campus.textbook.util.UserContext;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 全局模型属性：把 Session 中暂存的一次性提示信息搬到 Model 中，
 * 页面渲染后即从 Session 移除，避免刷新页面时重复提示。
 */
@ControllerAdvice
public class GlobalModelAdvice {

    private final MessageService messageService;

    public GlobalModelAdvice(MessageService messageService) {
        this.messageService = messageService;
    }

    @ModelAttribute("flashMessage")
    public String flashMessage(HttpSession session) {
        Object msg = session.getAttribute(GlobalExceptionHandler.FLASH_MESSAGE);
        if (msg == null) {
            return null;
        }
        session.removeAttribute(GlobalExceptionHandler.FLASH_MESSAGE);
        return msg.toString();
    }

    @ModelAttribute("unreadCount")
    public int unreadCount() {
        Long userId = UserContext.getUserId();
        return userId == null ? 0 : messageService.unreadCount(userId);
    }
}
