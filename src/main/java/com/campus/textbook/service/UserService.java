package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.dto.PasswordUpdateDTO;
import com.campus.textbook.dto.UserProfileDTO;
import com.campus.textbook.entity.User;
import com.campus.textbook.mapper.UserMapper;
import com.campus.textbook.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户资料服务。
 */
@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /** 按 ID 查询用户，不存在返回 null */
    public User getById(Long id) {
        return id == null ? null : userMapper.selectById(id);
    }

    /**
     * 修改个人资料。
     *
     * @return 更新后的用户
     */
    @Transactional(rollbackFor = Exception.class)
    public User updateProfile(Long userId, UserProfileDTO dto) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (dto.getRealName() != null && !dto.getRealName().isBlank()) {
            user.setRealName(dto.getRealName().trim());
        }
        user.setCollege(dto.getCollege());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        userMapper.updateById(user);
        return user;
    }

    /**
     * 修改密码。
     */
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, PasswordUpdateDTO dto) {
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的新密码不一致");
        }
        if (dto.getOldPassword().equals(dto.getNewPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!PasswordUtil.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        user.setPassword(PasswordUtil.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    /** 更新头像 URL */
    public void updateAvatar(Long userId, String avatarUrl) {
        User user = new User();
        user.setId(userId);
        user.setAvatar(avatarUrl);
        userMapper.updateById(user);
    }

    /** 统计某角色下的用户数（后台用） */
    public long countByRole(String role) {
        return userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getRole, role));
    }
}
