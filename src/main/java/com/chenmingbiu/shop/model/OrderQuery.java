package com.chenmingbiu.shop.model;

/**
 * 管理端订单查询条件：关键词（订单号 / 收货人 / 用户名）+ 状态 + 分页。
 */
public class OrderQuery {

    private String keyword;
    private String status;
    private int page = 1;
    private int pageSize = 10;

    public int getOffset() {
        return (Math.max(page, 1) - 1) * pageSize;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
