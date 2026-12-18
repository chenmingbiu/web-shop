package com.chenmingbiu.shop.model;

import java.io.Serializable;

/**
 * 商品分类。productCount 非表字段，由联表统计带出，用于管理端展示。
 */
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private int sortOrder;
    private long productCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public long getProductCount() {
        return productCount;
    }

    public void setProductCount(long productCount) {
        this.productCount = productCount;
    }
}
