package com.campus.textbook.interceptor;

import com.campus.textbook.common.Result;
import com.campus.textbook.entity.User;
import com.campus.textbook.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理员权限拦截器：拦截 {@code /admin/**} 下所有请求。
 */
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        User user = UserContext.getUser(session);

        if (user == null) {
            deny(request, response, Result.CODE_UNAUTHORIZED, "请先登录");
            return false;
        }
        if (!user.isAdmin()) {
            deny(request, response, Result.CODE_FORBIDDEN, "无管理员权限");
            return false;
        }
        return true;
    }

    private void deny(HttpServletRequest request, HttpServletResponse response, int code, String msg) {
        if (isAjax(request)) {
            response.setStatus(code);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            try {
                response.getWriter().write(
                        "{\"code\":" + code + ",\"msg\":\"" + msg + "\",\"data\":null}");
            } catch (Exception ignored) {
                // 忽略写入失败
            }
            return;
        }
        try {
            response.sendRedirect(request.getContextPath() + "/403");
        } catch (Exception ignored) {
            // 忽略跳转失败
        }
    }

    private boolean isAjax(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json") && !accept.contains("text/html");
    }
}
