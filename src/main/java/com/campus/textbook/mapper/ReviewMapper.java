package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.entity.Review;
import com.campus.textbook.vo.ReviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 评价 Mapper。
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /** 某教材的平均分 */
    BigDecimal avgByTextbook(@Param("textbookId") Long textbookId);

    /** 某教材的评价条数 */
    int countByTextbook(@Param("textbookId") Long textbookId);

    /** 某教材的评价列表（联表带出评价人与教材名） */
    List<ReviewVO> listByTextbook(@Param("textbookId") Long textbookId, @Param("limit") int limit);

    /** 某订单某评价人是否已评价（一单一评） */
    int existsByOrderAndReviewer(@Param("orderId") Long orderId, @Param("reviewerId") Long reviewerId);

    /** 查询某订单某评价人的评价 */
    Review selectByOrderAndReviewer(@Param("orderId") Long orderId, @Param("reviewerId") Long reviewerId);

    /** 我发出的评价 */
    IPage<ReviewVO> pageByReviewer(IPage<ReviewVO> page, @Param("userId") Long userId);

    /** 我收到的评价 */
    IPage<ReviewVO> pageByReviewee(IPage<ReviewVO> page, @Param("userId") Long userId);

    /** 后台评价列表 */
    IPage<ReviewVO> pageAll(IPage<ReviewVO> page, @Param("keyword") String keyword);

    /** 逻辑删除评价 */
    int logicalDelete(@Param("id") Long id);

    /** 某用户收到的平均评分 */
    BigDecimal avgByReviewee(@Param("userId") Long userId);
}
