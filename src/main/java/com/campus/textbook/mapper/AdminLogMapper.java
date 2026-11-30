package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.entity.AdminLog;
import com.campus.textbook.vo.AdminLogVO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理操作日志 Mapper。
 */
@Mapper
public interface AdminLogMapper extends BaseMapper<AdminLog> {

    /** 日志分页（带管理员姓名） */
    IPage<AdminLogVO> pageAll(IPage<AdminLogVO> page);
}
