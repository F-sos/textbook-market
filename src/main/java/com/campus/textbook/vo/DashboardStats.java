package com.campus.textbook.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 管理后台数据看板。
 */
public class DashboardStats implements Serializable {

    private long userCount;
    private long studentCount;
    private long bookCount;
    private long onSaleCount;
    private long pendingAuditCount;
    private long orderCount;
    private long completedOrderCount;
    private long pendingReportCount;
    private long reviewCount;
    private BigDecimal revenue = BigDecimal.ZERO;

    public long getUserCount() { return userCount; }
    public void setUserCount(long userCount) { this.userCount = userCount; }
    public long getStudentCount() { return studentCount; }
    public void setStudentCount(long studentCount) { this.studentCount = studentCount; }
    public long getBookCount() { return bookCount; }
    public void setBookCount(long bookCount) { this.bookCount = bookCount; }
    public long getOnSaleCount() { return onSaleCount; }
    public void setOnSaleCount(long onSaleCount) { this.onSaleCount = onSaleCount; }
    public long getPendingAuditCount() { return pendingAuditCount; }
    public void setPendingAuditCount(long pendingAuditCount) { this.pendingAuditCount = pendingAuditCount; }
    public long getOrderCount() { return orderCount; }
    public void setOrderCount(long orderCount) { this.orderCount = orderCount; }
    public long getCompletedOrderCount() { return completedOrderCount; }
    public void setCompletedOrderCount(long completedOrderCount) { this.completedOrderCount = completedOrderCount; }
    public long getPendingReportCount() { return pendingReportCount; }
    public void setPendingReportCount(long pendingReportCount) { this.pendingReportCount = pendingReportCount; }
    public long getReviewCount() { return reviewCount; }
    public void setReviewCount(long reviewCount) { this.reviewCount = reviewCount; }
    public BigDecimal getRevenue() { return revenue; }
    public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
}
