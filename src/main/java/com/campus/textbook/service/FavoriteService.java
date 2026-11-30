package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.enums.ConditionLevel;
import com.campus.textbook.entity.Favorite;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.mapper.FavoriteMapper;
import com.campus.textbook.mapper.TextbookMapper;
import com.campus.textbook.vo.FavoriteVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 收藏服务。
 */
@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final TextbookMapper textbookMapper;

    public FavoriteService(FavoriteMapper favoriteMapper, TextbookMapper textbookMapper) {
        this.favoriteMapper = favoriteMapper;
        this.textbookMapper = textbookMapper;
    }

    /**
     * 收藏 / 取消收藏。
     *
     * @return true 表示本次为收藏，false 表示取消收藏
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean toggle(Long userId, Long textbookId) {
        Textbook textbook = textbookMapper.selectById(textbookId);
        if (textbook == null) {
            throw new BusinessException("教材不存在");
        }
        if (favoriteMapper.exists(userId, textbookId) > 0) {
            favoriteMapper.deleteByUserAndTextbook(userId, textbookId);
            return false;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setTextbookId(textbookId);
        favoriteMapper.insert(favorite);
        return true;
    }

    /** 是否已收藏 */
    public boolean isFavorited(Long userId, Long textbookId) {
        return userId != null && textbookId != null
                && favoriteMapper.exists(userId, textbookId) > 0;
    }

    /** 我的收藏分页 */
    public PageResult<FavoriteVO> page(Long userId, int page, int size) {
        Page<FavoriteVO> p = new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
        IPage<FavoriteVO> result = favoriteMapper.pageByUser(p, userId);
        for (FavoriteVO vo : result.getRecords()) {
            ConditionLevel level = ConditionLevel.of(vo.getConditionLevel());
            vo.setConditionLevelDesc(level == null ? vo.getConditionLevel() : level.getDesc());
        }
        return PageResult.of(result);
    }
}
