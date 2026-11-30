package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.textbook.entity.TextbookImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教材图片 Mapper。
 */
@Mapper
public interface TextbookImageMapper extends BaseMapper<TextbookImage> {

    /** 某教材的全部图片（按排序升序） */
    List<TextbookImage> listByTextbookId(@Param("textbookId") Long textbookId);

    /** 删除某教材的全部图片 */
    int deleteByTextbookId(@Param("textbookId") Long textbookId);
}
