package com.campus.textbook.dto;

import com.campus.textbook.common.PageQuery;

/**
 * 教材列表查询入参。
 */
public class TextbookQueryDTO extends PageQuery {

    /** 关键词：书名 / ISBN / 作者 / 课程名 */
    private String keyword;

    /** 类别 ID */
    private Long categoryId;

    /** 所属学院 */
    private String college;

    /** 对应课程名 */
    private String courseName;

    /** 价格下限 */
    private java.math.BigDecimal minPrice;

    /** 价格上限 */
    private java.math.BigDecimal maxPrice;

    /** 成色 */
    private String conditionLevel;

    /** 交易方式：PICKUP / EXPRESS */
    private String tradeMethod;

    /** 排序：latest / price_asc / price_desc / sales / rating / hot */
    private String sort = "latest";

    /** 卖家 ID（“我的发布”列表用） */
    private Long sellerId;

    /** 审核状态（前台固定 APPROVED；卖家自己的列表用） */
    private String auditStatus;

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public java.math.BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(java.math.BigDecimal minPrice) { this.minPrice = minPrice; }
    public java.math.BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(java.math.BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    public String getConditionLevel() { return conditionLevel; }
    public void setConditionLevel(String conditionLevel) { this.conditionLevel = conditionLevel; }
    public String getTradeMethod() { return tradeMethod; }
    public void setTradeMethod(String tradeMethod) { this.tradeMethod = tradeMethod; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public String getAuditStatus() { return auditStatus; }
    public void setAuditStatus(String auditStatus) { this.auditStatus = auditStatus; }

    /** 关键词去掉首尾空格，空白视为未传 */
    public String getKeywordTrimmed() {
        return keyword == null || keyword.isBlank() ? null : keyword.trim();
    }
}
