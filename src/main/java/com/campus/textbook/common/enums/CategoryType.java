package com.campus.textbook.common.enums;

/**
 * 教材类别大类。
 */
public enum CategoryType {

    COURSE("课程教材"),
    EXAM("考研专区"),
    COMPETITION("竞赛书籍"),
    TOOL("工具书 / 考证"),
    OTHER("其他闲置");

    private final String desc;

    CategoryType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public static CategoryType of(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        for (CategoryType t : values()) {
            if (t.name().equalsIgnoreCase(name.trim())) {
                return t;
            }
        }
        return null;
    }
}
