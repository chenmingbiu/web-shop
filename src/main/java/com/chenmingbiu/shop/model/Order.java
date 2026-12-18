package com.chenmingbiu.shop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单。收货人/电话/地址为下单时快照。
 * 状态：pending_payment → paid → shipped → completed，另有 cancelled。
 */
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String PENDING_PAYMENT = "pending_payment";
    public static final String PAID = "paid";
    public static final String SHIPPED = "shipped";
    public static final String COMPLETED = "completed";
    public static final String CANCELLED = "cancelled";

    private Long id;
    private String orderNo;
    private long userId;
    /** 联表展示字段：下单用户名（管理端列表用，非表字段） */
    private String username;
    private String status;
    private BigDecimal totalAmount;
    private String receiver;
    private String phone;
    private String address;
    private Date createdAt;
    private Date paidAt;
    private Date shippedAt;
    private Date completedAt;
    private Date cancelledAt;

    public String getStatusText() {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case PENDING_PAYMENT -> "待付款";
            case PAID -> "已付款";
            case SHIPPED -> "已发货";
            case COMPLETED -> "已完成";
            case CANCELLED -> "已取消";
            default -> status;
        };
    }

    public boolean isPendingPayment() {
        return PENDING_PAYMENT.equals(status);
    }

    public boolean isPaid() {
        return PAID.equals(status);
    }

    public boolean isShipped() {
        return SHIPPED.equals(status);
    }

    public boolean isCompleted() {
        return COMPLETED.equals(status);
    }

    public boolean isCancelled() {
        return CANCELLED.equals(status);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Date paidAt) {
        this.paidAt = paidAt;
    }

    public Date getShippedAt() {
        return shippedAt;
    }

    public void setShippedAt(Date shippedAt) {
        this.shippedAt = shippedAt;
    }

    public Date getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Date completedAt) {
        this.completedAt = completedAt;
    }

    public Date getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(Date cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
}
