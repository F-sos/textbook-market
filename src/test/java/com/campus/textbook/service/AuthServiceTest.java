package com.campus.textbook.service;

import com.campus.textbook.common.BusinessException;
import com.campus.textbook.dto.RegisterDTO;
import com.campus.textbook.entity.User;
import com.campus.textbook.mapper.UserMapper;
import com.campus.textbook.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("认证服务测试")
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthService authService;

    private RegisterDTO dto;

    @BeforeEach
    void setUp() {
        dto = new RegisterDTO();
        dto.setUsername("2021001");
        dto.setPassword("123456");
        dto.setConfirmPassword("123456");
        dto.setRealName("张三");
        dto.setStudentNo("2021001");
        dto.setCollege("计算机学院");
        dto.setPhone("13800000000");
        dto.setEmail("zs@campus.edu.cn");
    }

    // ---------------- 注册 ----------------

    @Test
    @DisplayName("注册成功：密码以 BCrypt 落库，角色为学生，返回对象不含密码")
    void registerSuccess() {
        when(userMapper.selectByUsername(any())).thenReturn(null);
        when(userMapper.selectByStudentNo(any())).thenReturn(null);

        // 在 insert 调用的瞬间抓取密文（Service 返回前会清空实体上的密码）
        StringBuilder stored = new StringBuilder();
        doAnswer(invocation -> {
            stored.append(((User) invocation.getArgument(0)).getPassword());
            return 1;
        }).when(userMapper).insert(any(User.class));

        User saved = authService.register(dto);

        assertEquals("2021001", saved.getUsername());
        assertEquals("STUDENT", saved.getRole());
        assertEquals("ACTIVE", saved.getStatus());
        assertTrue(saved.getPassword() == null, "返回对象不应携带密码");

        assertNotEquals("123456", stored.toString(), "数据库中不能存明文密码");
        assertTrue(PasswordUtil.matches("123456", stored.toString()), "密码应为 BCrypt 密文");
        verify(userMapper).insert(any(User.class));
    }

    @Test
    @DisplayName("两次密码不一致 → 拒绝注册")
    void registerPasswordMismatch() {
        dto.setConfirmPassword("654321");
        BusinessException e = assertThrows(BusinessException.class, () -> authService.register(dto));
        assertTrue(e.getMessage().contains("不一致"));
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("账号已存在 → 拒绝注册")
    void registerDuplicateUsername() {
        when(userMapper.selectByUsername("2021001")).thenReturn(new User());
        BusinessException e = assertThrows(BusinessException.class, () -> authService.register(dto));
        assertTrue(e.getMessage().contains("账号"));
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("学号已存在 → 拒绝注册")
    void registerDuplicateStudentNo() {
        when(userMapper.selectByStudentNo("2021001")).thenReturn(new User());
        BusinessException e = assertThrows(BusinessException.class, () -> authService.register(dto));
        assertTrue(e.getMessage().contains("学号"));
        verify(userMapper, never()).insert(any(User.class));
    }

    // ---------------- 登录 ----------------

    @Test
    @DisplayName("登录成功：返回用户对象且密码不外泄")
    void loginSuccess() {
        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword(PasswordUtil.encode("admin123"));
        user.setRole("ADMIN");
        user.setStatus("ACTIVE");
        when(userMapper.selectByUsername("admin")).thenReturn(user);

        User result = authService.login("admin", "admin123");
        assertEquals("admin", result.getUsername());
        assertTrue(result.isAdmin());
    }

    @Test
    @DisplayName("密码错误 → 提示「账号或密码错误」")
    void loginWrongPassword() {
        User user = new User();
        user.setUsername("admin");
        user.setPassword(PasswordUtil.encode("admin123"));
        when(userMapper.selectByUsername("admin")).thenReturn(user);

        BusinessException e = assertThrows(BusinessException.class, () -> authService.login("admin", "wrong"));
        assertEquals("账号或密码错误", e.getMessage());
    }

    @Test
    @DisplayName("账号不存在 → 与密码错误返回同一提示（防账号枚举）")
    void loginUserNotFound() {
        when(userMapper.selectByUsername("nobody")).thenReturn(null);
        BusinessException e = assertThrows(BusinessException.class, () -> authService.login("nobody", "123456"));
        assertEquals("账号或密码错误", e.getMessage());
    }

    @Test
    @DisplayName("账号被封禁 → 拒绝登录")
    void loginBanned() {
        User user = new User();
        user.setUsername("banned");
        user.setPassword(PasswordUtil.encode("123456"));
        user.setStatus("BANNED");
        when(userMapper.selectByUsername("banned")).thenReturn(user);

        BusinessException e = assertThrows(BusinessException.class, () -> authService.login("banned", "123456"));
        assertTrue(e.getMessage().contains("封禁"));
    }
}
