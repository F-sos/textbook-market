package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.enums.ConditionLevel;
import com.campus.textbook.dto.TextbookQueryDTO;
import com.campus.textbook.entity.Category;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.TextbookImage;
import com.campus.textbook.entity.User;
import com.campus.textbook.mapper.CategoryMapper;
import com.campus.textbook.mapper.ReviewMapper;
import com.campus.textbook.mapper.TextbookImageMapper;
import com.campus.textbook.mapper.TextbookMapper;
import com.campus.textbook.mapper.UserMapper;
import com.campus.textbook.vo.ReviewVO;
import com.campus.textbook.vo.TextbookDetailVO;
import com.campus.textbook.vo.TextbookListVO;
import com.campus.textbook.vo.UserVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 教材服务（读部分：列表 / 详情 / 浏览量）。
 *
 * <p>写部分（发布、编辑、上下架、删除）在阶段 5 补充。</p>
 */
@Service
public class TextbookService {

    /** 详情页展示的评评价条数 */
    private static final int DETAIL_REVIEW_LIMIT = 10;

    /** 相关推荐条数 */
    private static final int RELATED_LIMIT = 4;

    private final TextbookMapper textbookMapper;
    private final TextbookImageMapper textbookImageMapper;
    private final CategoryMapper categoryMapper;
    private final ReviewMapper reviewMapper;
    private final UserMapper userMapper;

    public TextbookService(TextbookMapper textbookMapper,
                           TextbookImageMapper textbookImageMapper,
                           CategoryMapper categoryMapper,
                           ReviewMapper reviewMapper,
                           UserMapper userMapper) {
        this.textbookMapper = textbookMapper;
        this.textbookImageMapper = textbookImageMapper;
        this.categoryMapper = categoryMapper;
        this.reviewMapper = reviewMapper;
        this.userMapper = userMapper;
    }

    /**
     * 分页查询教材。
     *
     * @param query 查询条件（已含分页参数）
     * @return 分页结果
     */
    public PageResult<TextbookListVO> pageQuery(TextbookQueryDTO query) {
        IPage<TextbookListVO> page = textbookMapper.pageQuery(query.toPage(), query);
        for (TextbookListVO vo : page.getRecords()) {
            fillConditionDesc(vo);
        }
        return PageResult.of(page);
    }

    /**
     * 教材详情。
     *
     * @param id         教材 ID
     * @param viewerId   当前查看者（用于判断能否看未上架教材），可为 null
     * @param isAdmin    当前查看者是否管理员
     */
    public TextbookDetailVO getDetail(Long id, Long viewerId, boolean isAdmin) {
        Textbook textbook = textbookMapper.selectById(id);
        if (textbook == null) {
            throw new BusinessException("教材不存在或已下架");
        }
        // 未通过审核 / 已下架的教材，只有卖家本人与管理员可见
        boolean visible = textbook.isApproved()
                || isAdmin
                || (viewerId != null && viewerId.equals(textbook.getSellerId()));
        if (!visible) {
            throw new BusinessException("教材不存在或已下架");
        }

        TextbookDetailVO vo = new TextbookDetailVO();
        vo.setTextbook(textbook);

        // 图片
        List<String> images = new ArrayList<>();
        for (TextbookImage img : textbookImageMapper.listByTextbookId(id)) {
            images.add(img.getImageUrl());
        }
        if (images.isEmpty() && textbook.getCoverUrl() != null) {
            images.add(textbook.getCoverUrl());
        }
        vo.setImages(images);

        // 卖家
        User seller = userMapper.selectById(textbook.getSellerId());
        if (seller != null) {
            UserVO userVO = new UserVO(seller.getId(), seller.getRealName(), seller.getCollege(),
                    seller.getAvatar(), seller.getCreditScore());
            userVO.setSalesCount(textbookMapper.countBySeller(seller.getId()));
            vo.setSeller(userVO);
        }

        // 类别
        Category category = categoryMapper.selectById(textbook.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        // 评分聚合与评价
        BigDecimal avg = reviewMapper.avgByTextbook(id);
        vo.setAvgRating(avg == null ? BigDecimal.ZERO : avg);
        vo.setReviewCount(reviewMapper.countByTextbook(id));
        List<ReviewVO> reviews = reviewMapper.listByTextbook(id, DETAIL_REVIEW_LIMIT);
        vo.setReviews(reviews);

        // 相关推荐
        vo.setRelated(textbookMapper.listRelated(textbook.getCategoryId(), id, RELATED_LIMIT));

        return vo;
    }

    /** 首页最新上架教材 */
    public List<TextbookListVO> listLatest(int limit) {
        List<TextbookListVO> list = textbookMapper.listLatest(Math.min(Math.max(limit, 1), 12));
        for (TextbookListVO vo : list) {
            fillConditionDesc(vo);
        }
        return list;
    }

    /** 首页热门教材 */
    public List<TextbookListVO> listHot(int limit) {
        List<TextbookListVO> list = textbookMapper.listHot(Math.min(Math.max(limit, 1), 12));
        for (TextbookListVO vo : list) {
            fillConditionDesc(vo);
        }
        return list;
    }

    /** 浏览量 +1 */
    public void incrementView(Long id) {
        if (id != null) {
            textbookMapper.incrementView(id);
        }
    }

    public Textbook getEntityById(Long id) {
        return textbookMapper.selectById(id);
    }

    /** 填充成色中文描述 */
    private void fillConditionDesc(TextbookListVO vo) {
        ConditionLevel level = ConditionLevel.of(vo.getConditionLevel());
        vo.setConditionLevelDesc(level == null ? vo.getConditionLevel() : level.getDesc());
    }
}
