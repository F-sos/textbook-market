package com.campus.textbook.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 全局异常处理。
 *
 * <p>分流策略：</p>
 * <ul>
 *   <li>AJAX 请求（{@code X-Requested-With: XMLHttpRequest} 或 Accept 含 application/json）→ 返回 {@link Result} JSON</li>
 *   <li>普通页面请求 → 携带提示信息重定向回来源页（会话暂存），无来源时回首页</li>
 *   <li>未预期异常 → 渲染 500 错误页并记录日志</li>
 * </ul>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 会话中暂存一次性提示信息的 key */
    public static final String FLASH_MESSAGE = "flashMessage";

    // ---------------- 业务异常 ----------------
    @ExceptionHandler(BusinessException.class)
    public Object handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常: {}", e.getMessage());
        if (isAjax(request)) {
            return Result.fail(e.getCode(), e.getMessage());
        }
        return redirectBack(request, e.getMessage());
    }

    // ---------------- 参数校验异常（@RequestBody / @ModelAttribute） ----------------
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        return handleInvalid(msg, request);
    }

    @ExceptionHandler(BindException.class)
    public Object handleBindException(BindException e, HttpServletRequest request) {
        String msg = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        return handleInvalid(msg, request);
    }

    // ---------------- 唯一索引冲突 ----------------
    @ExceptionHandler(DuplicateKeyException.class)
    public Object handleDuplicateKey(DuplicateKeyException e, HttpServletRequest request) {
        log.warn("唯一约束冲突: {}", e.getMessage());
        return handleInvalid("数据已存在，请勿重复提交", request);
    }

    // ---------------- 上传体积超限 ----------------
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Object handleUploadTooLarge(MaxUploadSizeExceededException e, HttpServletRequest request) {
        return handleInvalid("文件体积超出限制（最大 2MB）", request);
    }

    // ---------------- 资源不存在（404） ----------------
    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNoResourceFound(NoResourceFoundException e, HttpServletRequest request) {
        log.warn("资源不存在: {}", request.getRequestURI());
        ModelAndView mv = new ModelAndView("error");
        mv.setStatus(HttpStatus.NOT_FOUND);
        mv.addObject("status", 404);
        mv.addObject("error", "页面不存在");
        mv.addObject("message", "你访问的页面可能已被删除或地址有误。");
        return mv;
    }

    // ---------------- 兜底 ----------------
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常, uri={}", request.getRequestURI(), e);
        ModelAndView mv = new ModelAndView("common/error");
        mv.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        mv.addObject("status", 500);
        mv.addObject("message", "服务器开小差了，请稍后重试");
        return mv;
    }

    // ---------------- 私有工具 ----------------
    private Object handleInvalid(String msg, HttpServletRequest request) {
        if (isAjax(request)) {
            return Result.fail(msg);
        }
        return redirectBack(request, msg);
    }

    /** 重定向回来源页面，并把提示信息暂存到 Session（由页面模板读取后清除） */
    private String redirectBack(HttpServletRequest request, String message) {
        HttpSession session = request.getSession(true);
        session.setAttribute(FLASH_MESSAGE, message);
        String target = extractPath(request, request.getHeader("Referer"));
        return target == null ? "redirect:/" : "redirect:" + target;
    }

    /** 从 Referer 头中取出站内路径（含 query），非站内地址返回 null */
    private String extractPath(HttpServletRequest request, String referer) {
        if (referer == null || referer.isBlank()) {
            return null;
        }
        try {
            java.net.URI uri = java.net.URI.create(referer);
            String path = uri.getPath();
            if (path == null || path.isBlank()) {
                return null;
            }
            String ctx = request.getContextPath();
            if (!ctx.isEmpty() && !path.startsWith(ctx)) {
                return null;
            }
            return uri.getQuery() == null ? path : path + "?" + uri.getQuery();
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /** 是否为 AJAX 请求 */
    private boolean isAjax(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json")
                && !accept.contains("text/html");
    }
}
