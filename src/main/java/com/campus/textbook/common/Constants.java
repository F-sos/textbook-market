package com.campus.textbook.common;

/**
 * 全局常量。
 */
public final class Constants {

    private Constants() {
    }

    // ---------------- Session ----------------
    /** Session 中存放当前登录用户的 key */
    public static final String SESSION_USER = "user";
    /** Session 中存放登录后需要跳转回的目标路径 */
    public static final String SESSION_REDIRECT = "redirect";

    // ---------------- 分页 ----------------
    public static final int DEFAULT_PAGE_SIZE = 12;
    public static final int MAX_PAGE_SIZE = 50;

    // ---------------- 业务 ----------------
    /** 订单号前缀 */
    public static final String ORDER_NO_PREFIX = "TB";
    /** 每笔订单最大购买数量 */
    public static final int MAX_ORDER_QUANTITY = 5;

    // ---------------- 上传 ----------------
    /** 上传文件 URL 前缀 */
    public static final String UPLOAD_URL_PREFIX = "/uploads";
    /** 允许上传的图片扩展名 */
    public static final String[] ALLOWED_IMAGE_TYPES = {"jpg", "jpeg", "png", "gif", "webp"};
    /** 单文件最大字节数 2MB */
    public static final long MAX_UPLOAD_SIZE = 2L * 1024 * 1024;

    // ---------------- 角色 ----------------
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT";
}
