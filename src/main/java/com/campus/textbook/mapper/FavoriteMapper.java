package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.entity.Favorite;
import com.campus.textbook.vo.FavoriteVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 收藏 Mapper。
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

    /** 我的收藏分页 */
    IPage<FavoriteVO> pageByUser(IPage<FavoriteVO> page, @Param("userId") Long userId);

    /** 是否已收藏 */
    int exists(@Param("userId") Long userId, @Param("textbookId") Long textbookId);

    /** 取消收藏 */
    int deleteByUserAndTextbook(@Param("userId") Long userId, @Param("textbookId") Long textbookId);
}
