package com.campus.textbook.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 分页查询入参基类。DTO 继承本类即可获得分页能力。
 */
public class PageQuery {

    /** 默认每页条数 */
    public static final int DEFAULT_SIZE = 12;

    /** 每页最大条数，防止恶意传入超大 size 拖垮数据库 */
    public static final int MAX_SIZE = 50;

    private Integer page = 1;
    private Integer size = DEFAULT_SIZE;

    public Integer getPage() {
        return page == null || page < 1 ? 1 : page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        if (size == null || size < 1) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    /** 构造 MyBatis-Plus 分页对象 */
    public <T> Page<T> toPage() {
        return new Page<>(getPage(), getSize());
    }

    /** 偏移量，用于手写 SQL 的 LIMIT offset, size */
    public int getOffset() {
        return (getPage() - 1) * getSize();
    }
}
