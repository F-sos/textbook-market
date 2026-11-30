package com.campus.textbook.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("密码工具测试")
class PasswordUtilTest {

    /** 种子数据中的 BCrypt 密文 */
    private static final String ADMIN_123 = "$2a$10$HIZuRYfyd20CDirZB4nPLO9g.ClgY6S2XcpfkDNHkRI/qyhuI158W";
    private static final String STUDENT_123 = "$2a$10$GrXchQnZJj877ZuiG/Ke.uAPfMPVIrMIKMVuPhJKlikR4nqWb9tNi";

    @Test
    @DisplayName("加密后可以用明文校验通过")
    void encodeAndMatch() {
        String encoded = PasswordUtil.encode("123456");
        assertTrue(encoded.startsWith("$2a$10$"));
        assertTrue(PasswordUtil.matches("123456", encoded));
        assertFalse(PasswordUtil.matches("1234567", encoded));
    }

    @Test
    @DisplayName("相同明文两次加密结果不同（随机盐）")
    void saltIsRandom() {
        String a = PasswordUtil.encode("admin123");
        String b = PasswordUtil.encode("admin123");
        assertNotEquals(a, b);
        assertTrue(PasswordUtil.matches("admin123", a));
        assertTrue(PasswordUtil.matches("admin123", b));
    }

    @Test
    @DisplayName("可以校验种子数据中的既有密文")
    void matchSeedHash() {
        assertTrue(PasswordUtil.matches("admin123", ADMIN_123));
        assertTrue(PasswordUtil.matches("123456", STUDENT_123));
        assertFalse(PasswordUtil.matches("wrong-password", ADMIN_123));
    }

    @Test
    @DisplayName("空值与非法密文安全返回 false")
    void nullSafe() {
        assertFalse(PasswordUtil.matches(null, ADMIN_123));
        assertFalse(PasswordUtil.matches("123456", null));
        assertFalse(PasswordUtil.matches("123456", ""));
        assertFalse(PasswordUtil.matches("123456", "not-a-bcrypt-hash"));
    }

    @Test
    @DisplayName("空密码加密直接抛异常")
    void encodeEmptyThrows() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.encode(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.encode(null));
    }
}
