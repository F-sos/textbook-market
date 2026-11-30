package com.campus.textbook.interceptor;

import com.campus.textbook.common.Constants;
import com.campus.textbook.common.Result;
import com.campus.textbook.entity.User;
import com.campus.textbook.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录校验拦截器。
 *
 * <p>未登录时：AJAX 请求返回 401 JSON；普通页面请求重定向到登录页并携带 redirect 参数。</p>
 *
 * <p>被封禁（{@code status = BANNED}）的账号会被立即踢出登录态。</p>
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        User user = UserContext.getUser(session);

        if (user == null) {
            deny(request, response, Result.CODE_UNAUTHORIZED, "请先登录");
            return false;
        }

        if (!user.isActive()) {
            // 账号被封禁，清理登录态
            session.invalidate();
            deny(request, response, Result.CODE_FORBIDDEN, "账号已被封禁，请联系管理员");
            return false;
        }

        return true;
    }

    /** 未授权时的响应 */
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
        String target = request.getRequestURI();
        String query = request.getQueryString();
        if (query != null && !query.isBlank()) {
            target = target + "?" + query;
        }
        try {
            response.sendRedirect(request.getContextPath() + "/login?redirect=" + java.net.URLEncoder.encode(target, "UTF-8"));
        } catch (Exception ignored) {
            // 忽略跳转失败
        }
    }

    /** 是否为 AJAX 请求 */
    private boolean isAjax(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json") && !accept.contains("text/html");
    }

    /** 登录成功后跳转回原页面 */
    public static void rememberRedirect(HttpSession session, String target) {
        if (target != null && !target.isBlank() && !target.startsWith("/login")) {
            session.setAttribute(Constants.SESSION_REDIRECT, target);
        }
    }
}
