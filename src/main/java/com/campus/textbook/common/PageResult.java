package com.campus.textbook.common;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果出参。
 *
 * @param <T> 列表元素类型
 */
public class PageResult<T> implements Serializable {

    private List<T> list;
    private long total;
    private long page;
    private long size;
    private long pages;

    public PageResult() {
        this.list = Collections.emptyList();
    }

    public PageResult(List<T> list, long total, long page, long size) {
        this.list = list == null ? Collections.emptyList() : list;
        this.total = total;
        this.page = page;
        this.size = size;
        this.pages = size <= 0 ? 0 : (total + size - 1) / size;
    }

    /** 由 MyBatis-Plus 分页对象转换 */
    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    public static <T> PageResult<T> of(List<T> list, long total, long page, long size) {
        return new PageResult<>(list, total, page, size);
    }

    public static <T> PageResult<T> empty() {
        return new PageResult<>(Collections.emptyList(), 0, 1, PageQuery.DEFAULT_SIZE);
    }

    public boolean isEmpty() {
        return list == null || list.isEmpty();
    }

    /**
     * 分页条目的页码窗口（最多 5 个），用于渲染「上一页 1 2 3 4 5 下一页」。
     */
    public List<Long> getPageNumbers() {
        List<Long> numbers = new java.util.ArrayList<>();
        long total = pages;
        if (total <= 0) {
            return numbers;
        }
        long current = Math.max(1, page);
        long start = Math.max(1, current - 2);
        long end = Math.min(total, start + 4);
        start = Math.max(1, end - 4);
        for (long i = start; i <= end; i++) {
            numbers.add(i);
        }
        return numbers;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getPage() {
        return page;
    }

    public void setPage(long page) {
        this.page = page;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public long getPages() {
        return pages;
    }

    public void setPages(long pages) {
        this.pages = pages;
    }
}
