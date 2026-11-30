package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.textbook.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 教材类别 Mapper。
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /** 全部启用类别（按排序值升序） */
    List<Category> selectEnabled();
}
