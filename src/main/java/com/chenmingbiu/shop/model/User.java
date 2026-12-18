package com.chenmingbiu.shop.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户（顾客 / 管理员共表，role 区分）。JavaBean：无参构造 + getter/setter。
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String email;
    /** BCrypt 哈希，绝不存明文 */
    private String passwordHash;
    /** 角色：customer / admin */
    private String role;
    /** 是否启用（1 正常 / 0 停用） */
    private boolean active = true;
    private Date createdAt;

    /** 是否管理员（JSP EL 可写 ${user.admin}） */
    public boolean isAdmin() {
        return "admin".equals(role);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
