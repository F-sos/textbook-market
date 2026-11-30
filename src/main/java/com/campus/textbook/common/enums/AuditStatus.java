package com.campus.textbook.common.enums;

/**
 * 教材审核状态。
 */
public enum AuditStatus {

    PENDING("待审核"),
    APPROVED("审核通过"),
    REJECTED("审核驳回"),
    OFF_SHELF("已下架");

    private final String desc;

    AuditStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    /** 是否处于可被前台浏览的状态 */
    public boolean isVisible() {
        return this == APPROVED;
    }

    public static AuditStatus of(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        for (AuditStatus s : values()) {
            if (s.name().equalsIgnoreCase(name.trim())) {
                return s;
            }
        }
        return null;
    }
}
