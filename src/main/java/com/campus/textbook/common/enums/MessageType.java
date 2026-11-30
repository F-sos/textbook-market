package com.campus.textbook.common.enums;

/**
 * 站内消息类型。
 */
public enum MessageType {

    ORDER("订单通知"),
    AUDIT("审核通知"),
    SYSTEM("系统通知"),
    REVIEW("评价通知"),
    REPORT("举报处理通知");

    private final String desc;

    MessageType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public static MessageType of(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        for (MessageType t : values()) {
            if (t.name().equalsIgnoreCase(name.trim())) {
                return t;
            }
        }
        return null;
    }
}
