package com.chenmingbiu.shop.model;

/**
 * 商品查询条件（浏览 / 查询 / 管理端筛选共用）。
 */
public class ProductQuery {

    /** 关键词：匹配商品名称或描述 */
    private String keyword;
    /** 分类筛选，null 表示全部分类 */
    private Long categoryId;
    /** 状态筛选：on_sale / off_sale / null 不限（前台固定为 on_sale） */
    private String status;
    /** 排序：default / newest / price_asc / price_desc */
    private String sort = "default";
    private int page = 1;
    private int pageSize = 9;

    public int getOffset() {
        return (Math.max(page, 1) - 1) * pageSize;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
