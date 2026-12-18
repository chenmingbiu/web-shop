package com.chenmingbiu.shop.model;

import java.math.BigDecimal;

/**
 * 某一天的销售额（销售趋势图用）。
 */
public class DailySales {

    private final String label;
    private final BigDecimal amount;

    public DailySales(String label, BigDecimal amount) {
        this.label = label;
        this.amount = amount;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
