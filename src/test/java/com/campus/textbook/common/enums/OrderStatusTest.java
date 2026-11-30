package com.campus.textbook.common.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("订单状态机测试")
class OrderStatusTest {

    @Test
    @DisplayName("正常主流程：待确认 → 待付款 → 待交付 → 待评价 → 已完成")
    void happyPath() {
        assertTrue(OrderStatus.PENDING_CONFIRM.canTransitTo(OrderStatus.PENDING_PAYMENT));
        assertTrue(OrderStatus.PENDING_PAYMENT.canTransitTo(OrderStatus.PENDING_DELIVER));
        assertTrue(OrderStatus.PENDING_DELIVER.canTransitTo(OrderStatus.PENDING_REVIEW));
        assertTrue(OrderStatus.PENDING_REVIEW.canTransitTo(OrderStatus.COMPLETED));
    }

    @Test
    @DisplayName("待确认可以拒绝或取消")
    void rejectAndCancel() {
        assertTrue(OrderStatus.PENDING_CONFIRM.canTransitTo(OrderStatus.REJECTED));
        assertTrue(OrderStatus.PENDING_CONFIRM.canTransitTo(OrderStatus.CANCELLED));
    }

    @Test
    @DisplayName("已付款状态才能进入退款中")
    void refund() {
        assertTrue(OrderStatus.PENDING_PAYMENT.canTransitTo(OrderStatus.REFUNDING));
        assertTrue(OrderStatus.PENDING_DELIVER.canTransitTo(OrderStatus.REFUNDING));
        assertFalse(OrderStatus.PENDING_CONFIRM.canTransitTo(OrderStatus.REFUNDING));
        assertFalse(OrderStatus.PENDING_REVIEW.canTransitTo(OrderStatus.REFUNDING));
        assertTrue(OrderStatus.REFUNDING.canTransitTo(OrderStatus.REFUNDED));
    }

    @Test
    @DisplayName("终态不可再迁移")
    void terminalStates() {
        for (OrderStatus s : new OrderStatus[]{OrderStatus.COMPLETED, OrderStatus.CANCELLED,
                OrderStatus.REJECTED, OrderStatus.REFUNDED}) {
            assertTrue(s.isTerminal(), s + " 应为终态");
            assertTrue(s.nextStates().isEmpty(), s + " 不应有后继状态");
            assertFalse(s.canTransitTo(OrderStatus.PENDING_PAYMENT), s + " 不应能迁移");
        }
    }

    @Test
    @DisplayName("非法跳转被拒绝")
    void illegalTransit() {
        assertFalse(OrderStatus.PENDING_CONFIRM.canTransitTo(OrderStatus.COMPLETED));
        assertFalse(OrderStatus.PENDING_PAYMENT.canTransitTo(OrderStatus.COMPLETED));
        assertFalse(OrderStatus.COMPLETED.canTransitTo(OrderStatus.REFUNDING));
        assertFalse(OrderStatus.PENDING_CONFIRM.canTransitTo(null));
    }

    @Test
    @DisplayName("isInProgress 判定交易进行中")
    void inProgress() {
        assertTrue(OrderStatus.PENDING_CONFIRM.isInProgress());
        assertTrue(OrderStatus.PENDING_REVIEW.isInProgress());
        assertFalse(OrderStatus.COMPLETED.isInProgress());
        assertFalse(OrderStatus.CANCELLED.isInProgress());
    }

    @Test
    @DisplayName("isPaid 判定已付款")
    void paid() {
        assertTrue(OrderStatus.PENDING_DELIVER.isPaid());
        assertTrue(OrderStatus.COMPLETED.isPaid());
        assertTrue(OrderStatus.REFUNDED.isPaid());
        assertFalse(OrderStatus.PENDING_PAYMENT.isPaid());
        assertFalse(OrderStatus.PENDING_CONFIRM.isPaid());
    }

    @Test
    @DisplayName("按名称解析枚举")
    void parse() {
        assertEquals(OrderStatus.COMPLETED, OrderStatus.of("COMPLETED"));
        assertEquals(OrderStatus.COMPLETED, OrderStatus.of("completed"));
        assertEquals(OrderStatus.COMPLETED, OrderStatus.of("  Completed  "));
        assertNull(OrderStatus.of("NOT_EXIST"));
        assertNull(OrderStatus.of(null));
        assertNull(OrderStatus.of(""));
    }

    @Test
    @DisplayName("所有 9 种状态均有中文描述")
    void descriptions() {
        assertEquals(9, OrderStatus.values().length);
        for (OrderStatus s : OrderStatus.values()) {
            assertFalse(s.getDesc().isBlank(), s + " 缺少中文描述");
        }
    }
}
