package com.campus.textbook.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户公开信息（不含手机号、邮箱等隐私）。
 */
public class UserVO implements Serializable {

    private Long id;
    private String realName;
    private String college;
    private String avatar;
    private BigDecimal creditScore;
    /** 该用户累计成交量 */
    private Integer salesCount;

    public UserVO() {
    }

    public UserVO(Long id, String realName, String college, String avatar, BigDecimal creditScore) {
        this.id = id;
        this.realName = realName;
        this.college = college;
        this.avatar = avatar;
        this.creditScore = creditScore;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public BigDecimal getCreditScore() { return creditScore; }
    public void setCreditScore(BigDecimal creditScore) { this.creditScore = creditScore; }
    public Integer getSalesCount() { return salesCount; }
    public void setSalesCount(Integer salesCount) { this.salesCount = salesCount; }
}
