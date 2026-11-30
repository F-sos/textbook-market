package com.campus.textbook.util;

import com.campus.textbook.common.Constants;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 订单号生成器。
 *
 * <p>格式：{@code TB + yyyyMMddHHmmssSSS + 5位自增序列 + 3位随机数}，
 * 例如 {@code TB20261022153042123456123}，共 27 位。</p>
 *
 * <p>三段式设计保证唯一性：</p>
 * <ol>
 *   <li>毫秒级时间戳 —— 保证跨秒不重复；</li>
 *   <li>自增序列 —— 同一毫秒内并发下单也不会重复（JVM 内全局唯一）；</li>
 *   <li>随机后缀 —— 兜底多实例部署场景下的碰撞。</li>
 * </ol>
 */
public final class OrderNoGenerator {

    /** 毫秒精度时间戳格式 */
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    /** 自增序列模数：同一毫秒内最多容纳 100000 单 */
    private static final long SEQ_MOD = 100000L;

    /** 随机后缀取值范围 */
    private static final int RANDOM_BOUND = 1000;

    /** JVM 内全局自增序列 */
    private static final AtomicLong SEQUENCE = new AtomicLong(0);

    private OrderNoGenerator() {
    }

    /** 生成订单号 */
    public static String generate() {
        String timePart = LocalDateTime.now().format(FORMATTER);
        long seq = SEQUENCE.incrementAndGet() % SEQ_MOD;
        int random = ThreadLocalRandom.current().nextInt(RANDOM_BOUND);
        return Constants.ORDER_NO_PREFIX
                + timePart
                + String.format("%05d", seq)
                + String.format("%03d", random);
    }
}
