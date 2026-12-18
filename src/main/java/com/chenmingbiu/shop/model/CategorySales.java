package com.chenmingbiu.shop.model;

import java.math.BigDecimal;

/**
 * 分类销售额占比项。
 */
public class CategorySales {

    private final String name;
    private final BigDecimal amount;

    public CategorySales(String name, BigDecimal amount) {
        this.name = name;
        this.amount = amount;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
