package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.enums.OrderStatus;
import com.campus.textbook.dto.ReviewCreateDTO;
import com.campus.textbook.entity.Order;
import com.campus.textbook.entity.Review;
import com.campus.textbook.entity.User;
import com.campus.textbook.mapper.OrderMapper;
import com.campus.textbook.mapper.ReviewMapper;
import com.campus.textbook.mapper.UserMapper;
import com.campus.textbook.vo.ReviewVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 评价服务：完成订单后买卖双方互评。
 */
@Service
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final MessageService messageService;

    public ReviewService(ReviewMapper reviewMapper, OrderMapper orderMapper,
                         UserMapper userMapper, MessageService messageService) {
        this.reviewMapper = reviewMapper;
        this.orderMapper = orderMapper;
        this.userMapper = userMapper;
        this.messageService = messageService;
    }

    /**
     * 提交评价：仅已完成订单、仅订单双方、每个订单每人只能评价一次。
     */
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long userId, ReviewCreateDTO dto) {
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.isParticipant(userId)) {
            throw BusinessException.forbidden("无权评价该订单");
        }
        if (OrderStatus.of(order.getStatus()) != OrderStatus.COMPLETED) {
            throw new BusinessException("交易完成后才能评价");
        }
        if (reviewMapper.existsByOrderAndReviewer(order.getId(), userId) > 0) {
            throw new BusinessException("您已评价过该订单");
        }
        int rating = dto.getRating() == null ? 0 : dto.getRating();
        if (rating < 1 || rating > 5) {
            throw new BusinessException("评分需在 1~5 星之间");
        }
        Long revieweeId = order.isBuyer(userId) ? order.getSellerId() : order.getBuyerId();

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setTextbookId(order.getTextbookId());
        review.setReviewerId(userId);
        review.setRevieweeId(revieweeId);
        review.setRating(rating);
        review.setContent(dto.getContent() == null ? null : dto.getContent().trim());
        review.setIsAnonymous(Boolean.TRUE.equals(dto.getAnonymous()) ? 1 : 0);
        review.setIsDeleted(0);
        review.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(review);

        userMapper.recalculateCreditScore(revieweeId);

        User reviewer = userMapper.selectById(userId);
        String name = reviewer == null ? "对方" : reviewer.getRealName();
        messageService.send(revieweeId, userId, "REVIEW", "您收到一条新评价",
                name + " 给您留下了 " + rating + " 星评价。", "REVIEW", review.getId());
        return review.getId();
    }

    /** 是否已评价某订单 */
    public boolean hasReviewed(Long orderId, Long userId) {
        return reviewMapper.existsByOrderAndReviewer(orderId, userId) > 0;
    }

    /** 我发出的评价 */
    public PageResult<ReviewVO> listMine(Long userId, int page, int size) {
        Page<ReviewVO> p = page(page, size);
        IPage<ReviewVO> result = reviewMapper.pageByReviewer(p, userId);
        return PageResult.of(result);
    }

    /** 我收到的评价 */
    public PageResult<ReviewVO> listReceived(Long userId, int page, int size) {
        Page<ReviewVO> p = page(page, size);
        IPage<ReviewVO> result = reviewMapper.pageByReviewee(p, userId);
        return PageResult.of(result);
    }

    /** 后台评价列表 */
    public PageResult<ReviewVO> listAll(String keyword, int page, int size) {
        Page<ReviewVO> p = page(page, size);
        IPage<ReviewVO> result = reviewMapper.pageAll(p,
                keyword == null || keyword.isBlank() ? null : keyword.trim());
        return PageResult.of(result);
    }

    /** 后台删除违规评价 */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null || Integer.valueOf(1).equals(review.getIsDeleted())) {
            throw new BusinessException("评价不存在");
        }
        reviewMapper.logicalDelete(reviewId);
        userMapper.recalculateCreditScore(review.getRevieweeId());
    }

    private Page<ReviewVO> page(int page, int size) {
        return new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
    }
}
