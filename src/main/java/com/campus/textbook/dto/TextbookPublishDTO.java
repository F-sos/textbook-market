package com.campus.textbook.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 教材发布/编辑入参。
 */
public class TextbookPublishDTO {

    private Long id;

    @NotNull(message = "请选择教材类别")
    private Long categoryId;

    @NotBlank(message = "请填写书名")
    @Size(max = 100, message = "书名过长")
    private String title;

    @Size(max = 20, message = "ISBN 过长")
    private String isbn;

    @Size(max = 100, message = "作者过长")
    private String author;

    @Size(max = 100, message = "出版社过长")
    private String publisher;

    @Size(max = 30, message = "版次过长")
    private String edition;

    @Size(max = 100, message = "课程名过长")
    private String courseName;

    @Size(max = 50, message = "学院名称过长")
    private String college;

    @NotNull(message = "请填写售价")
    @DecimalMin(value = "0.00", message = "售价不能为负数")
    private BigDecimal price;

    @DecimalMin(value = "0.00", message = "原价不能为负数")
    private BigDecimal originalPrice;

    @NotBlank(message = "请选择成色")
    private String conditionLevel;

    @Size(max = 200, message = "成色描述过长")
    private String conditionDesc;

    @Size(max = 2000, message = "教材介绍过长")
    private String description;

    @NotBlank(message = "请选择交易方式")
    private String tradeMethod;

    @Size(max = 100, message = "交易地点过长")
    private String tradePlace;

    @Size(max = 50, message = "联系方式过长")
    private String contact;

    @NotNull(message = "请填写库存")
    @jakarta.validation.constraints.Min(value = 1, message = "库存至少为 1")
    private Integer stock;

    /** 上传的图片 URL 列表（由前端 JS 收集） */
    private java.util.List<String> imageUrls;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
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
    public java.util.List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(java.util.List<String> imageUrls) { this.imageUrls = imageUrls; }
}
