package com.campus.textbook.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("公共组件测试：Result / PageQuery / PageResult")
class CommonComponentsTest {

    // ---------------- Result ----------------

    @Test
    @DisplayName("成功响应体 code=200")
    void resultOk() {
        Result<String> r = Result.ok("data");
        assertTrue(r.isSuccess());
        assertEquals(200, r.getCode());
        assertEquals("操作成功", r.getMsg());
        assertEquals("data", r.getData());
    }

    @Test
    @DisplayName("失败响应体 code=400 / 401 / 403")
    void resultFail() {
        assertEquals(400, Result.fail("参数错误").getCode());
        assertEquals(401, Result.fail(Result.CODE_UNAUTHORIZED, "请先登录").getCode());
        assertEquals(403, Result.fail(Result.CODE_FORBIDDEN, "无权限").getCode());
        assertFalse(Result.fail("x").isSuccess());
    }

    // ---------------- PageQuery ----------------

    @Test
    @DisplayName("分页参数非法时回落到默认值")
    void pageQueryFallback() {
        PageQuery q = new PageQuery();
        assertEquals(1, q.getPage());
        assertEquals(12, q.getSize());

        q.setPage(0);
        q.setSize(0);
        assertEquals(1, q.getPage());
        assertEquals(12, q.getSize());

        q.setPage(-5);
        q.setSize(-5);
        assertEquals(1, q.getPage());
        assertEquals(12, q.getSize());
    }

    @Test
    @DisplayName("每页条数上限 50")
    void pageQueryMaxSize() {
        PageQuery q = new PageQuery();
        q.setSize(9999);
        assertEquals(50, q.getSize());
    }

    @Test
    @DisplayName("偏移量与 MP 分页对象")
    void pageQueryOffset() {
        PageQuery q = new PageQuery();
        q.setPage(3);
        q.setSize(20);
        assertEquals(40, q.getOffset());
        Page<String> page = q.toPage();
        assertEquals(3, page.getCurrent());
        assertEquals(20, page.getSize());
    }

    // ---------------- PageResult ----------------

    @Test
    @DisplayName("总页数向上取整")
    void pageResultPages() {
        PageResult<String> r = PageResult.of(List.of("a", "b"), 25, 1, 12);
        assertEquals(25, r.getTotal());
        assertEquals(3, r.getPages());
        assertEquals(2, r.getList().size());
        assertFalse(r.isEmpty());
    }

    @Test
    @DisplayName("空结果")
    void pageResultEmpty() {
        PageResult<String> r = PageResult.empty();
        assertTrue(r.isEmpty());
        assertEquals(0, r.getTotal());
        assertNotNull(r.getList());
    }

    @Test
    @DisplayName("由 MP 分页对象转换")
    void pageResultFromPage() {
        Page<String> page = new Page<>(1, 12);
        page.setRecords(List.of("x"));
        page.setTotal(30);
        PageResult<String> r = PageResult.of(page);
        assertEquals(30, r.getTotal());
        assertEquals(3, r.getPages());
        assertEquals(1, r.getList().size());
    }

    // ---------------- BusinessException ----------------

    @Test
    @DisplayName("业务异常默认 400，携带自定义 code")
    void businessException() {
        BusinessException e = new BusinessException("库存不足");
        assertEquals(400, e.getCode());
        assertEquals("库存不足", e.getMessage());

        assertEquals(401, BusinessException.unauthorized("请先登录").getCode());
        assertEquals(403, BusinessException.forbidden("无权限").getCode());
        assertNull(new BusinessException("x").getCause());
    }
}
