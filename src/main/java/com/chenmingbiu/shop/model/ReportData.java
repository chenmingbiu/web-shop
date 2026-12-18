package com.chenmingbiu.shop.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售统计报表数据。
 */
public class ReportData {

    /** 有效销售额：已付款 / 已发货 / 已完成的订单金额合计 */
    private BigDecimal totalSales;
    /** 全部订单数 */
    private long orderCount;
    /** 有效订单数（已付款及以上） */
    private long paidOrderCount;
    /** 客单价 = 有效销售额 / 有效订单数 */
    private BigDecimal avgOrderValue;
    /** 已售商品件数 */
    private long totalQuantitySold;
    /** 近 7 天每日销售额（无销售的日期补 0） */
    private List<DailySales> dailySales;
    /** 商品销量 Top 5 */
    private List<ProductSales> topProducts;
    /** 分类销售额占比 */
    private List<CategorySales> categorySales;
    /** 订单状态分布 */
    private List<StatusStat> statusStats;

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }

    public long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(long orderCount) {
        this.orderCount = orderCount;
    }

    public long getPaidOrderCount() {
        return paidOrderCount;
    }

    public void setPaidOrderCount(long paidOrderCount) {
        this.paidOrderCount = paidOrderCount;
    }

    public BigDecimal getAvgOrderValue() {
        return avgOrderValue;
    }

    public void setAvgOrderValue(BigDecimal avgOrderValue) {
        this.avgOrderValue = avgOrderValue;
    }

    public long getTotalQuantitySold() {
        return totalQuantitySold;
    }

    public void setTotalQuantitySold(long totalQuantitySold) {
        this.totalQuantitySold = totalQuantitySold;
    }

    public List<DailySales> getDailySales() {
        return dailySales;
    }

    public void setDailySales(List<DailySales> dailySales) {
        this.dailySales = dailySales;
    }

    public List<ProductSales> getTopProducts() {
        return topProducts;
    }

    public void setTopProducts(List<ProductSales> topProducts) {
        this.topProducts = topProducts;
    }

    public List<CategorySales> getCategorySales() {
        return categorySales;
    }

    public void setCategorySales(List<CategorySales> categorySales) {
        this.categorySales = categorySales;
    }

    public List<StatusStat> getStatusStats() {
        return statusStats;
    }

    public void setStatusStats(List<StatusStat> statusStats) {
        this.statusStats = statusStats;
    }
}
