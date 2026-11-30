package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户 Mapper。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /** 按登录账号查询 */
    User selectByUsername(@Param("username") String username);

    /** 按学号查询 */
    User selectByStudentNo(@Param("studentNo") String studentNo);

    /** 按角色查询用户列表（后台管理用） */
    List<User> listByRole(@Param("role") String role);

    /** 修改账号状态：ACTIVE / BANNED */
    int updateStatus(@Param("userId") Long userId, @Param("status") String status);

    /** 调整信用分（新增评价后累加） */
    int updateCreditScore(@Param("userId") Long userId, @Param("delta") BigDecimal delta);

    /** 后台用户分页 */
    IPage<User> pageUsers(IPage<User> page,
                          @Param("keyword") String keyword,
                          @Param("role") String role,
                          @Param("status") String status);

    /** 按收到的评价重新计算信用分 */
    int recalculateCreditScore(@Param("userId") Long userId);

    /** 重置密码 */
    int resetPassword(@Param("userId") Long userId, @Param("password") String encodedPassword);
}
