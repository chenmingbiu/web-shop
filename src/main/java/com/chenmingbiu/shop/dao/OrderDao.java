package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.Order;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 订单表 JDBC 访问对象。
 * insert、markPaid 接受外部 Connection —— 由 OrderService 统一控制事务边界。
 */
@Repository
public class OrderDao {

    private static final String COLUMNS =
            "id, order_no, user_id, status, total_amount, receiver, phone, address, "
                    + "created_at, paid_at, shipped_at, completed_at, cancelled_at";

    private final DataSource dataSource;

    public OrderDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 事务内：写入订单并回填自增主键 */
    public long insert(Connection conn, Order o) throws SQLException {
        String sql = "INSERT INTO orders (order_no, user_id, status, total_amount, receiver, phone, address) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getOrderNo());
            ps.setLong(2, o.getUserId());
            ps.setString(3, o.getStatus());
            ps.setBigDecimal(4, o.getTotalAmount());
            ps.setString(5, o.getReceiver());
            ps.setString(6, o.getPhone());
            ps.setString(7, o.getAddress());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    o.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("INSERT 未返回自增主键");
    }

    public Optional<Order> findById(long id) {
        return queryOne("SELECT " + COLUMNS + " FROM orders WHERE id = ?", id);
    }

    /** 某用户的订单列表：新订单在前 */
    public List<Order> findByUser(long userId) {
        String sql = "SELECT " + COLUMNS + " FROM orders WHERE user_id = ? ORDER BY id DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询订单列表失败", e);
        }
        return list;
    }

    /** 事务内：待付款 → 已付款（带状态条件，防并发重复支付） */
    public boolean markPaid(Connection conn, long orderId) throws SQLException {
        String sql = "UPDATE orders SET status = 'paid', paid_at = NOW() WHERE id = ? AND status = 'pending_payment'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    private Optional<Order> queryOne(String sql, long id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询订单失败", e);
        }
    }

    static Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setOrderNo(rs.getString("order_no"));
        o.setUserId(rs.getLong("user_id"));
        o.setStatus(rs.getString("status"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setReceiver(rs.getString("receiver"));
        o.setPhone(rs.getString("phone"));
        o.setAddress(rs.getString("address"));
        o.setCreatedAt(rs.getTimestamp("created_at"));
        o.setPaidAt(rs.getTimestamp("paid_at"));
        o.setShippedAt(rs.getTimestamp("shipped_at"));
        o.setCompletedAt(rs.getTimestamp("completed_at"));
        o.setCancelledAt(rs.getTimestamp("cancelled_at"));
        return o;
    }
}
