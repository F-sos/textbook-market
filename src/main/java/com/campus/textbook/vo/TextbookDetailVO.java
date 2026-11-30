package com.campus.textbook.vo;

import com.campus.textbook.entity.Textbook;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 教材详情视图：教材全字段 + 图片 + 卖家 + 评分聚合 + 评价 + 相关推荐。
 */
public class TextbookDetailVO implements Serializable {

    /** 教材主体 */
    private Textbook textbook;

    /** 图片 URL 列表（封面在前） */
    private List<String> images = new ArrayList<>();

    /** 卖家公开信息 */
    private UserVO seller;

    /** 类别名称 */
    private String categoryName;

    /** 平均评分 */
    private BigDecimal avgRating = BigDecimal.ZERO;

    /** 评价条数 */
    private int reviewCount;

    /** 该教材收到的评价 */
    private List<ReviewVO> reviews = new ArrayList<>();

    /** 同类别相关推荐 */
    private List<TextbookListVO> related = new ArrayList<>();

    public Textbook getTextbook() { return textbook; }
    public void setTextbook(Textbook textbook) { this.textbook = textbook; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public UserVO getSeller() { return seller; }
    public void setSeller(UserVO seller) { this.seller = seller; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public BigDecimal getAvgRating() { return avgRating; }
    public void setAvgRating(BigDecimal avgRating) { this.avgRating = avgRating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public List<ReviewVO> getReviews() { return reviews; }
    public void setReviews(List<ReviewVO> reviews) { this.reviews = reviews; }
    public List<TextbookListVO> getRelated() { return related; }
    public void setRelated(List<TextbookListVO> related) { this.related = related; }
}
