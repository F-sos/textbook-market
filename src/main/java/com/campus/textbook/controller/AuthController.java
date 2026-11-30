package com.campus.textbook.controller;

import com.campus.textbook.common.Constants;
import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.dto.LoginDTO;
import com.campus.textbook.dto.RegisterDTO;
import com.campus.textbook.entity.User;
import com.campus.textbook.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 认证控制器：注册 / 登录 / 登出。
 */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 登录页 */
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect,
                            HttpSession session,
                            Model model) {
        // 已登录直接回首页
        if (session != null && session.getAttribute(Constants.SESSION_USER) != null) {
            return "redirect:/";
        }
        model.addAttribute("redirect", redirect);
        model.addAttribute("loginForm", new LoginDTO());
        model.addAttribute("current", "login");
        return "auth/login";
    }

    /** 提交登录 */
    @PostMapping("/auth/login")
    public String doLogin(@Valid @ModelAttribute("loginForm") LoginDTO form,
                          BindingResult bindingResult,
                          HttpServletRequest request) {
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }

        User user = authService.login(form.getUsername(), form.getPassword());

        HttpSession session = request.getSession(true);
        // 防会话固定：登录成功后更换 Session ID
        request.changeSessionId();
        session.setAttribute(Constants.SESSION_USER, user);

        // 登录成功后跳回原目标页
        String target = form.getRedirect();
        if (target == null || target.isBlank()) {
            Object remembered = session.getAttribute(Constants.SESSION_REDIRECT);
            target = remembered == null ? null : remembered.toString();
            session.removeAttribute(Constants.SESSION_REDIRECT);
        }
        if (target == null || target.isBlank() || !target.startsWith("/") || target.startsWith("//")) {
            target = "/";
        }
        return "redirect:" + target;
    }

    /** 注册页 */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerForm", new RegisterDTO());
        model.addAttribute("current", "register");
        return "auth/register";
    }

    /** 提交注册 */
    @PostMapping("/auth/register")
    public String doRegister(@Valid @ModelAttribute("registerForm") RegisterDTO form,
                             BindingResult bindingResult,
                             HttpSession session) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        authService.register(form);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "注册成功，请使用新账号登录");
        return "redirect:/login";
    }

    /** 登出 */
    @GetMapping("/auth/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }
}
