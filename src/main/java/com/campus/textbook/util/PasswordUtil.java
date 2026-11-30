package com.campus.textbook.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具：BCrypt 加盐哈希与校验。
 *
 * <p>只使用 spring-security-crypto，不引入整套 Spring Security。</p>
 */
public final class PasswordUtil {

    /** BCrypt 强度因子，10 为安全性与性能的平衡点 */
    private static final int STRENGTH = 10;

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder(STRENGTH);

    private PasswordUtil() {
    }

    /** 加密明文密码 */
    public static String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return ENCODER.encode(rawPassword);
    }

    /**
     * 校验密码。
     *
     * @param rawPassword     用户输入的明文
     * @param encodedPassword 数据库中的 BCrypt 密文
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null || encodedPassword.isBlank()) {
            return false;
        }
        try {
            return ENCODER.matches(rawPassword, encodedPassword);
        } catch (IllegalArgumentException ex) {
            // 密文格式非法（例如历史遗留的明文密码）
            return false;
        }
    }
}
