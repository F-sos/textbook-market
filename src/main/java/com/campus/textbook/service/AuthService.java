package com.campus.textbook.service;

import com.campus.textbook.common.BusinessException;
import com.campus.textbook.dto.RegisterDTO;
import com.campus.textbook.entity.User;
import com.campus.textbook.mapper.UserMapper;
import com.campus.textbook.util.PasswordUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务：注册与登录。
 */
@Service
public class AuthService {

    private final UserMapper userMapper;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 注册新用户。
     *
     * @return 新用户（不含密码）
     */
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        if (userMapper.selectByUsername(dto.getUsername()) != null) {
            throw new BusinessException("该账号已被注册");
        }
        if (userMapper.selectByStudentNo(dto.getStudentNo()) != null) {
            throw new BusinessException("该学号已被注册");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(PasswordUtil.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setStudentNo(dto.getStudentNo());
        user.setCollege(dto.getCollege());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setRole("STUDENT");
        user.setStatus("ACTIVE");
        user.setCreditScore(new java.math.BigDecimal("0.00"));
        user.setAvatar("/img/avatar-placeholder.svg");
        user.setIsDeleted(0);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 并发注册时唯一索引兜底
            throw new BusinessException("该账号或学号已被注册");
        }
        user.setPassword(null);
        return user;
    }

    /**
     * 登录校验。
     *
     * @param username   登录账号
     * @param rawPassword 明文密码
     * @return 登录成功的用户
     */
    public User login(String username, String rawPassword) {
        User user = userMapper.selectByUsername(username);
        // 账号不存在与密码错误返回同一提示，避免账号枚举
        if (user == null || !PasswordUtil.matches(rawPassword, user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        if (!user.isActive()) {
            throw new BusinessException("账号已被封禁，请联系管理员");
        }
        return user;
    }

    /** 按账号查询用户（不抛异常） */
    public User findByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
}
