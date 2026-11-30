package com.campus.textbook.controller;

import com.campus.textbook.common.Constants;
import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.dto.PasswordUpdateDTO;
import com.campus.textbook.dto.UserProfileDTO;
import com.campus.textbook.entity.User;
import com.campus.textbook.service.UserService;
import com.campus.textbook.util.UserContext;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 用户中心控制器：资料维护、修改密码。
 *
 * <p>路径全部在 {@code /user/**} 下，已由 {@code AuthInterceptor} 统一做登录校验。</p>
 */
@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 个人资料页 */
    @GetMapping("/profile")
    public String profile(Model model) {
        User user = UserContext.requireUser();
        User fresh = userService.getById(user.getId());

        UserProfileDTO form = new UserProfileDTO();
        if (fresh != null) {
            form.setRealName(fresh.getRealName());
            form.setCollege(fresh.getCollege());
            form.setPhone(fresh.getPhone());
            form.setEmail(fresh.getEmail());
        }
        model.addAttribute("profileForm", form);
        model.addAttribute("user", fresh);
        model.addAttribute("current", "profile");
        return "user/profile";
    }

    /** 保存资料 */
    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") UserProfileDTO form,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model) {
        User current = UserContext.requireUser();
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.getById(current.getId()));
            model.addAttribute("current", "profile");
            return "user/profile";
        }
        User updated = userService.updateProfile(current.getId(), form);
        // 同步 Session 中的用户，保证导航栏实时显示
        session.setAttribute(Constants.SESSION_USER, updated);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "资料已保存");
        return "redirect:/user/profile";
    }

    /** 修改密码页 */
    @GetMapping("/password")
    public String passwordPage(Model model) {
        model.addAttribute("passwordForm", new PasswordUpdateDTO());
        model.addAttribute("current", "password");
        return "user/password";
    }

    /** 提交修改密码 */
    @PostMapping("/password")
    public String updatePassword(@Valid @ModelAttribute("passwordForm") PasswordUpdateDTO form,
                                 BindingResult bindingResult,
                                 HttpSession session) {
        if (bindingResult.hasErrors()) {
            return "user/password";
        }
        User current = UserContext.requireUser();
        userService.changePassword(current.getId(), form);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "密码修改成功，请牢记新密码");
        return "redirect:/user/profile";
    }

    /** 我的发布（阶段 4 实现，这里先跳转占位） */
    @GetMapping("/my-books")
    public String myBooks() {
        return "redirect:/books/my";
    }

    /** 我的订单（阶段 6 实现，这里先跳转占位） */
    @GetMapping("/my-orders")
    public String myOrders() {
        return "redirect:/orders";
    }
}
