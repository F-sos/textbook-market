package com.campus.textbook.common.enums;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * 订单状态 + 状态机。
 *
 * <p>状态流转规则集中定义在本枚举中，Service 层只调用一次 {@link #canTransitTo(OrderStatus)} 断言，
 * 使非法流转在编译期可查、单元测试期可全覆盖。</p>
 *
 * <pre>
 * PENDING_CONFIRM ──接受──▶ PENDING_PAYMENT ──付款──▶ PENDING_DELIVER ──交付──▶ PENDING_REVIEW ──收货──▶ COMPLETED
 *        │ 拒绝                 │ 取消                    │ 取消                     │
 *        ▼                      ▼                         ▼                          │
 *     REJECTED               CANCELLED                 CANCELLED                   │
 *                               └──────── 申请退款 ───────▶ REFUNDING ──▶ REFUNDED
 * </pre>
 */
public enum OrderStatus {

    PENDING_CONFIRM("待卖家确认"),
    PENDING_PAYMENT("待付款"),
    PENDING_DELIVER("待交付"),
    PENDING_REVIEW("待评价"),
    COMPLETED("已完成"),
    CANCELLED("已取消"),
    REJECTED("已拒绝"),
    REFUNDING("退款中"),
    REFUNDED("已退款");

    private final String desc;

    OrderStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    /** 状态机迁移表：当前状态 -> 允许迁移到的目标状态集合 */
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            PENDING_CONFIRM, EnumSet.of(PENDING_PAYMENT, REJECTED, CANCELLED),
            PENDING_PAYMENT, EnumSet.of(PENDING_DELIVER, CANCELLED, REFUNDING),
            PENDING_DELIVER, EnumSet.of(PENDING_REVIEW, CANCELLED, REFUNDING),
            PENDING_REVIEW, EnumSet.of(COMPLETED),
            REFUNDING, EnumSet.of(REFUNDED, PENDING_PAYMENT),
            COMPLETED, EnumSet.noneOf(OrderStatus.class),
            CANCELLED, EnumSet.noneOf(OrderStatus.class),
            REJECTED, EnumSet.noneOf(OrderStatus.class),
            REFUNDED, EnumSet.noneOf(OrderStatus.class)
    );

    /**
     * 判断能否从当前状态迁移到目标状态。
     *
     * @param target 目标状态
     * @return true 表示允许迁移
     */
    public boolean canTransitTo(OrderStatus target) {
        if (target == null) {
            return false;
        }
        return TRANSITIONS.get(this).contains(target);
    }

    /** 当前状态允许迁移到的全部目标状态 */
    public Set<OrderStatus> nextStates() {
        return Collections.unmodifiableSet(TRANSITIONS.get(this));
    }

    /** 是否为终态（不可再变更） */
    public boolean isTerminal() {
        return TRANSITIONS.get(this).isEmpty();
    }

    /** 是否处于「交易进行中、尚未结束」的状态（不可再次取消） */
    public boolean isInProgress() {
        return this == PENDING_CONFIRM || this == PENDING_PAYMENT
                || this == PENDING_DELIVER || this == PENDING_REVIEW;
    }

    /** 是否已付款（含已付款后的状态，用于判断能否退款） */
    public boolean isPaid() {
        return this == PENDING_DELIVER || this == PENDING_REVIEW
                || this == COMPLETED || this == REFUNDING || this == REFUNDED;
    }

    /** 按枚举名解析，解析失败返回 null */
    public static OrderStatus of(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        for (OrderStatus s : values()) {
            if (s.name().equalsIgnoreCase(name.trim())) {
                return s;
            }
        }
        return null;
    }
}
