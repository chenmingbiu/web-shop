package com.chenmingbiu.shop.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车条目（联表带出商品名称、价格、库存等展示字段）。
 */
public class CartItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private long userId;
    private long productId;
    private int quantity;

    /* ---- 联表字段 ---- */
    private String productName;
    private BigDecimal price;
    private int stock;
    private String imageUrl;
    private String productStatus;

    public boolean isOnSale() {
        return "on_sale".equals(productStatus);
    }

    public boolean isStockEnough() {
        return quantity <= stock;
    }

    public BigDecimal getSubtotal() {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getProductId() {
        return productId;
    }

    public void setProductId(long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(String productStatus) {
        this.productStatus = productStatus;
    }
}
