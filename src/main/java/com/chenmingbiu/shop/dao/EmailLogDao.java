package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.EmailLog;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 邮件台账表 JDBC 访问对象。
 */
@Repository
public class EmailLogDao {

    private final DataSource dataSource;

    public EmailLogDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 先落一条 pending 记录，发送结果稍后回写 */
    public long insert(EmailLog e) {
        String sql = "INSERT INTO email_logs (order_id, type, recipient, subject, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (e.getOrderId() == null) {
                ps.setNull(1, java.sql.Types.BIGINT);
            } else {
                ps.setLong(1, e.getOrderId());
            }
            ps.setString(2, e.getType());
            ps.setString(3, e.getRecipient());
            ps.setString(4, e.getSubject());
            ps.setString(5, e.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    e.setId(id);
                    return id;
                }
            }
            throw new SQLException("INSERT 未返回自增主键");
        } catch (SQLException ex) {
            throw new DataAccessException("写入邮件台账失败", ex);
        }
    }

    /** 回写发送成功：状态 sent、记录发送时间 */
    public void updateSent(long id) {
        String sql = "UPDATE email_logs SET status = 'sent', sent_at = NOW(), error_msg = NULL WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("更新邮件台账失败", ex);
        }
    }

    /** 回写发送失败：状态 failed、记录错误与重试次数 */
    public void updateFailed(long id, String errorMsg) {
        String sql = "UPDATE email_logs SET status = 'failed', error_msg = ?, retries = retries + 1 WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, errorMsg);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("更新邮件台账失败", ex);
        }
    }

    /** 某订单的全部邮件记录（新记录在前） */
    public List<EmailLog> findByOrderId(long orderId) {
        String sql = "SELECT id, order_id, type, recipient, subject, status, error_msg, retries, created_at, sent_at "
                + "FROM email_logs WHERE order_id = ? ORDER BY id DESC";
        List<EmailLog> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            throw new DataAccessException("查询邮件台账失败", ex);
        }
        return list;
    }

    /** ResultSet → EmailLog 映射 */
    private static EmailLog mapRow(ResultSet rs) throws SQLException {
        EmailLog e = new EmailLog();
        e.setId(rs.getLong("id"));
        long oid = rs.getLong("order_id");
        e.setOrderId(rs.wasNull() ? null : oid);
        e.setType(rs.getString("type"));
        e.setRecipient(rs.getString("recipient"));
        e.setSubject(rs.getString("subject"));
        e.setStatus(rs.getString("status"));
        e.setErrorMsg(rs.getString("error_msg"));
        e.setRetries(rs.getInt("retries"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        e.setSentAt(rs.getTimestamp("sent_at"));
        return e;
    }
}
