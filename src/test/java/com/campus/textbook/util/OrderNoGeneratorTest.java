package com.campus.textbook.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("订单号生成器测试")
class OrderNoGeneratorTest {

    @Test
    @DisplayName("格式为 TB + 17位时间戳 + 5位序列 + 3位随机数，共 27 位")
    void format() {
        String no = OrderNoGenerator.generate();
        assertEquals(27, no.length(), "订单号长度应为 27，实际: " + no);
        assertTrue(no.startsWith("TB"), "订单号应以 TB 开头: " + no);
        assertTrue(no.substring(2).matches("\\d{25}"), "后 25 位应为数字: " + no);
    }

    @Test
    @DisplayName("连续生成 5000 个不重复")
    void unique() {
        Set<String> set = new HashSet<>();
        for (int i = 0; i < 5000; i++) {
            set.add(OrderNoGenerator.generate());
        }
        assertEquals(5000, set.size(), "订单号出现重复");
    }

    @Test
    @DisplayName("并发生成 2000 个不重复")
    void concurrentUnique() throws InterruptedException {
        int threads = 16;
        int perThread = 200;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        Set<String> set = java.util.Collections.synchronizedSet(new HashSet<>());

        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                try {
                    for (int i = 0; i < perThread; i++) {
                        set.add(OrderNoGenerator.generate());
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        assertTrue(latch.await(30, TimeUnit.SECONDS));
        pool.shutdownNow();
        assertEquals(threads * perThread, set.size(), "并发场景下订单号出现重复");
    }
}
