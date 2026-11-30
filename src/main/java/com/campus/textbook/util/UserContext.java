package com.campus.textbook.util;

import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.Constants;
import com.campus.textbook.common.Result;
import com.campus.textbook.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 当前登录用户的会话工具。
 *
 * <p>登录信息保存在 Session 的 {@link Constants#SESSION_USER} 属性中，
 * 本工具同时支持显式传入 {@link HttpSession} 与从 ThreadLocal 隐式获取两种方式。</p>
 */
public final class UserContext {

    private UserContext() {
    }

    /** 获取当前请求（可能为 null） */
    private static HttpServletRequest currentRequest() {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes sra) {
            return sra.getRequest();
        }
        return null;
    }

    /** 获取当前 Session（可能为 null） */
    public static HttpSession currentSession() {
        HttpServletRequest request = currentRequest();
        return request == null ? null : request.getSession(false);
    }

    /** 获取当前登录用户，未登录返回 null */
    public static User getUser() {
        return getUser(currentSession());
    }

    /** 获取当前登录用户，未登录返回 null */
    public static User getUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(Constants.SESSION_USER);
        return obj instanceof User user ? user : null;
    }

    /** 获取当前登录用户 ID，未登录返回 null */
    public static Long getUserId() {
        User user = getUser();
        return user == null ? null : user.getId();
    }

    /** 获取当前登录用户 ID，未登录返回 null */
    public static Long getUserId(HttpSession session) {
        User user = getUser(session);
        return user == null ? null : user.getId();
    }

    /** 获取当前登录用户，未登录抛 401 异常 */
    public static User requireUser() {
        User user = getUser();
        if (user == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "请先登录");
        }
        return user;
    }

    /** 获取当前登录用户，未登录抛 401 异常 */
    public static User requireUser(HttpSession session) {
        User user = getUser(session);
        if (user == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "请先登录");
        }
        return user;
    }

    /** 获取当前登录用户，未登录或非管理员抛异常 */
    public static User requireAdmin() {
        User user = requireUser();
        if (!user.isAdmin()) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "无管理员权限");
        }
        return user;
    }

    /** 获取当前登录用户，非管理员抛 403 异常 */
    public static User requireAdmin(HttpSession session) {
        User user = requireUser(session);
        if (!user.isAdmin()) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "无管理员权限");
        }
        return user;
    }

    /** 当前是否已登录 */
    public static boolean isLoggedIn() {
        return getUser() != null;
    }

    /** 当前是否已登录且为管理员 */
    public static boolean isAdmin() {
        User user = getUser();
        return user != null && user.isAdmin();
    }
}
