package com.chenmingbiu.shop.model;

import java.util.List;

/**
 * 分页结果封装：当前页数据 + 总数 + 页码信息。
 */
public class PageResult<T> {

    private final List<T> items;
    private final long total;
    private final int page;
    private final int pageSize;

    public PageResult(List<T> items, long total, int page, int pageSize) {
        this.items = items;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
    }

    /** 当前页数据 */
    public List<T> getItems() {
        return items;
    }

    /** 符合条件的总记录数 */
    public long getTotal() {
        return total;
    }

    /** 当前页码（从 1 开始） */
    public int getPage() {
        return page;
    }

    /** 每页条数 */
    public int getPageSize() {
        return pageSize;
    }

    /** 总页数（无数据时为 1） */
    public int getTotalPages() {
        return total == 0 ? 1 : (int) ((total + pageSize - 1) / pageSize);
    }

    /** 是否有上一页 */
    public boolean isHasPrev() {
        return page > 1;
    }

    /** 是否有下一页 */
    public boolean isHasNext() {
        return page < getTotalPages();
    }
}
