package com.chenmingbiu.shop.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 邮件发送台账记录。type：order_confirm（订单确认）/ ship_notify（发货通知）。
 */
public class EmailLog implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String TYPE_ORDER_CONFIRM = "order_confirm";
    public static final String TYPE_SHIP_NOTIFY = "ship_notify";

    private Long id;
    private Long orderId;
    private String type;
    private String recipient;
    private String subject;
    private String status;
    private String errorMsg;
    private int retries;
    private Date createdAt;
    private Date sentAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public int getRetries() {
        return retries;
    }

    public void setRetries(int retries) {
        this.retries = retries;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getSentAt() {
        return sentAt;
    }

    public void setSentAt(Date sentAt) {
        this.sentAt = sentAt;
    }
}
