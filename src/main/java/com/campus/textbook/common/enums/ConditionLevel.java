package com.campus.textbook.common.enums;

/**
 * 教材成色。
 */
public enum ConditionLevel {

    NEW("全新", 10),
    ALMOST_NEW("九成新", 9),
    GOOD("八成新", 8),
    FAIR("七成新", 7),
    POOR("六成新及以下", 6);

    private final String desc;
    private final int score;

    ConditionLevel(String desc, int score) {
        this.desc = desc;
        this.score = score;
    }

    public String getDesc() {
        return desc;
    }

    /** 成色对应的折算分值（满 10 分） */
    public int getScore() {
        return score;
    }

    public static ConditionLevel of(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        for (ConditionLevel c : values()) {
            if (c.name().equalsIgnoreCase(name.trim())) {
                return c;
            }
        }
        return null;
    }
}
