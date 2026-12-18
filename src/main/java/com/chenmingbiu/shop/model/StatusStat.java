package com.chenmingbiu.shop.model;

/**
 * 订单状态分布项。
 */
public class StatusStat {

    private final String status;
    private final String label;
    private final long count;

    public StatusStat(String status, String label, long count) {
        this.status = status;
        this.label = label;
        this.count = count;
    }

    public String getStatus() {
        return status;
    }

    public String getLabel() {
        return label;
    }

    public long getCount() {
        return count;
    }
}
