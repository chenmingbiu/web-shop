package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.Payment;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * 支付流水表 JDBC 访问对象。
 */
@Repository
public class PaymentDao {

    private final DataSource dataSource;

    public PaymentDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 事务内：写入支付流水并回填主键 */
    public long insert(Connection conn, Payment p) throws SQLException {
        String sql = "INSERT INTO payments (order_id, payment_no, method, amount, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.getOrderId());
            ps.setString(2, p.getPaymentNo());
            ps.setString(3, p.getMethod());
            ps.setBigDecimal(4, p.getAmount());
            ps.setString(5, p.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    p.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("INSERT 未返回自增主键");
    }

    /** 某订单最新一条支付流水 */
    public Optional<Payment> findLatestByOrderId(long orderId) {
        String sql = "SELECT id, order_id, payment_no, method, amount, status, paid_at "
                + "FROM payments WHERE order_id = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getLong("id"));
                    p.setOrderId(rs.getLong("order_id"));
                    p.setPaymentNo(rs.getString("payment_no"));
                    p.setMethod(rs.getString("method"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    p.setStatus(rs.getString("status"));
                    p.setPaidAt(rs.getTimestamp("paid_at"));
                    return Optional.of(p);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询支付流水失败", e);
        }
    }
}
