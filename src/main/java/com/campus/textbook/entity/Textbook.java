package com.campus.textbook.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教材实体，对应表 {@code textbook}（核心表）。
 */
@TableName("textbook")
public class Textbook implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 卖家 ID */
    private Long sellerId;

    /** 类别 ID */
    private Long categoryId;

    /** 书名 */
    private String title;

    private String isbn;

    private String author;

    private String publisher;

    /** 版次 */
    private String edition;

    /** 对应课程名 */
    private String courseName;

    /** 所属学院 */
    private String college;

    /** 封面图 URL */
    private String coverUrl;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 售价 */
    private BigDecimal price;

    /** 成色：NEW / ALMOST_NEW / GOOD / FAIR / POOR */
    private String conditionLevel;

    /** 成色补充描述 */
    private String conditionDesc;

    /** 教材介绍 */
    private String description;

    /** 交易方式：PICKUP 校内自取 / EXPRESS 邮寄 */
    private String tradeMethod;

    /** 交易地点 */
    private String tradePlace;

    /** 联系方式 */
    private String contact;

    /** 库存 */
    private Integer stock;

    /** 成交量 */
    private Integer sales;

    /** 浏览量 */
    private Integer viewCount;

    /** 审核状态：PENDING / APPROVED / REJECTED / OFF_SHELF */
    private String auditStatus;

    /** 审核意见 / 驳回理由 */
    private String auditRemark;

    /** 审核人 ID */
    private Long auditorId;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    @TableField("is_deleted")
    private Integer isDeleted;

    /** 发布时间 */
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /** 是否处于前台可见状态 */
    public boolean isOnSale() {
        return "APPROVED".equals(auditStatus) && stock != null && stock > 0;
    }

    /** 是否已被卖家下架 */
    public boolean isOffShelf() {
        return "OFF_SHELF".equals(auditStatus);
    }

    /** 是否审核通过 */
    public boolean isApproved() {
        return "APPROVED".equals(auditStatus);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public String getEdition() { return edition; }
    public void setEdition(String edition) { this.edition = edition; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getConditionLevel() { return conditionLevel; }
    public void setConditionLevel(String conditionLevel) { this.conditionLevel = conditionLevel; }
    public String getConditionDesc() { return conditionDesc; }
    public void setConditionDesc(String conditionDesc) { this.conditionDesc = conditionDesc; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTradeMethod() { return tradeMethod; }
    public void setTradeMethod(String tradeMethod) { this.tradeMethod = tradeMethod; }
    public String getTradePlace() { return tradePlace; }
    public void setTradePlace(String tradePlace) { this.tradePlace = tradePlace; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getSales() { return sales; }
    public void setSales(Integer sales) { this.sales = sales; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public String getAuditStatus() { return auditStatus; }
    public void setAuditStatus(String auditStatus) { this.auditStatus = auditStatus; }
    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }
    public Long getAuditorId() { return auditorId; }
    public void setAuditorId(Long auditorId) { this.auditorId = auditorId; }
    public LocalDateTime getAuditTime() { return auditTime; }
    public void setAuditTime(LocalDateTime auditTime) { this.auditTime = auditTime; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
