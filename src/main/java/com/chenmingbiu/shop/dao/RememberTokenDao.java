package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.RememberToken;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

/**
 * remember_tokens 表 JDBC 访问对象。
 */
@Repository
public class RememberTokenDao {

    private final DataSource dataSource;

    public RememberTokenDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 保存一条“记住我”令牌 */
    public void insert(RememberToken token) {
        String sql = "INSERT INTO remember_tokens (user_id, selector, token_hash, expires_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, token.getUserId());
            ps.setString(2, token.getSelector());
            ps.setString(3, token.getTokenHash());
            ps.setTimestamp(4, new Timestamp(token.getExpiresAt().getTime()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("保存记住我令牌失败", e);
        }
    }

    /** 按 selector 查令牌 */
    public Optional<RememberToken> findBySelector(String selector) {
        String sql = "SELECT id, user_id, selector, token_hash, expires_at, created_at"
                + " FROM remember_tokens WHERE selector = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, selector);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RememberToken t = new RememberToken();
                    t.setId(rs.getLong("id"));
                    t.setUserId(rs.getLong("user_id"));
                    t.setSelector(rs.getString("selector"));
                    t.setTokenHash(rs.getString("token_hash"));
                    t.setExpiresAt(rs.getTimestamp("expires_at"));
                    t.setCreatedAt(rs.getTimestamp("created_at"));
                    return Optional.of(t);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询记住我令牌失败", e);
        }
    }

    /** 删除指定 selector 的令牌（注销 / 过期清理时用） */
    public void deleteBySelector(String selector) {
        String sql = "DELETE FROM remember_tokens WHERE selector = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, selector);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("删除记住我令牌失败", e);
        }
    }
}
