package com.chenmingbiu.shop.model;

import java.math.BigDecimal;

/**
 * 商品销量排行项。
 */
public class ProductSales {

    private final String productName;
    private final long quantity;
    private final BigDecimal amount;

    public ProductSales(String productName, long quantity, BigDecimal amount) {
        this.productName = productName;
        this.quantity = quantity;
        this.amount = amount;
    }

    public String getProductName() {
        return productName;
    }

    public long getQuantity() {
        return quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
