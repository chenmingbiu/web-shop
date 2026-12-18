package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.Order;
import com.chenmingbiu.shop.model.OrderQuery;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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

    /** 按 ID 查订单 */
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

    /** 已付款 → 已发货（状态条件保证只有已付款订单能被发货） */
    public boolean markShipped(long orderId) {
        String sql = "UPDATE orders SET status = 'shipped', shipped_at = NOW() WHERE id = ? AND status = 'paid'";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("订单发货失败", e);
        }
    }

    /** 已发货 → 已完成（仅订单所属用户可确认收货） */
    public boolean markCompleted(long orderId, long userId) {
        String sql = "UPDATE orders SET status = 'completed', completed_at = NOW() "
                + "WHERE id = ? AND user_id = ? AND status = 'shipped'";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("确认收货失败", e);
        }
    }

    /** 事务内：取消订单（待付款；allowPaid=true 时已付款也可取消，视为模拟退款） */
    public boolean markCancelled(Connection conn, long orderId, boolean allowPaid) throws SQLException {
        String sql = allowPaid
                ? "UPDATE orders SET status = 'cancelled', cancelled_at = NOW() "
                  + "WHERE id = ? AND status IN ('pending_payment', 'paid')"
                : "UPDATE orders SET status = 'cancelled', cancelled_at = NOW() "
                  + "WHERE id = ? AND status = 'pending_payment'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    /** 管理端订单查询：关键词（订单号 / 收货人 / 用户名）+ 状态 + 分页，带下单用户名 */
    public List<Order> search(OrderQuery q) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(q, params);
        String sql = "SELECT o.id, o.order_no, o.user_id, o.status, o.total_amount, o.receiver, o.phone, o.address, "
                + "o.created_at, o.paid_at, o.shipped_at, o.completed_at, o.cancelled_at, u.username "
                + "FROM orders o JOIN users u ON o.user_id = u.id " + where
                + " ORDER BY o.id DESC LIMIT ?, ?";
        params.add(q.getOffset());
        params.add(q.getPageSize());
        List<Order> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapRow(rs);
                    o.setUsername(rs.getString("username"));
                    list.add(o);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询订单列表失败", e);
        }
        return list;
    }

    /** 统计符合条件的订单数（管理端分页用） */
    public long count(OrderQuery q) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(q, params);
        String sql = "SELECT COUNT(*) FROM orders o JOIN users u ON o.user_id = u.id " + where;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计订单数失败", e);
        }
    }

    /** 拼接动态查询条件（关键词 / 状态），参数加入 params 列表 */
    private static String buildWhere(OrderQuery q, List<Object> params) {
        StringBuilder sb = new StringBuilder("WHERE 1 = 1 ");
        if (q.getKeyword() != null && !q.getKeyword().isBlank()) {
            sb.append("AND (o.order_no LIKE ? OR o.receiver LIKE ? OR u.username LIKE ?) ");
            String like = "%" + q.getKeyword().trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (q.getStatus() != null && !q.getStatus().isBlank()) {
            sb.append("AND o.status = ? ");
            params.add(q.getStatus());
        }
        return sb.toString();
    }

    /** 按 ID 查询单条订单的公共实现 */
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
