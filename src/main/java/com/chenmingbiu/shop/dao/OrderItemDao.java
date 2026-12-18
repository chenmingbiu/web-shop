package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.OrderItem;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单明细表 JDBC 访问对象。
 */
@Repository
public class OrderItemDao {

    private final DataSource dataSource;

    public OrderItemDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 事务内：写入一条订单明细 */
    public void insert(Connection conn, OrderItem item) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity, subtotal) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, item.getOrderId());
            ps.setLong(2, item.getProductId());
            ps.setString(3, item.getProductName());
            ps.setBigDecimal(4, item.getUnitPrice());
            ps.setInt(5, item.getQuantity());
            ps.setBigDecimal(6, item.getSubtotal());
            ps.executeUpdate();
        }
    }

    /** 查询某订单的全部明细（按明细 ID 升序） */
    public List<OrderItem> findByOrderId(long orderId) {
        String sql = "SELECT id, order_id, product_id, product_name, unit_price, quantity, subtotal "
                + "FROM order_items WHERE order_id = ? ORDER BY id ASC";
        List<OrderItem> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem it = new OrderItem();
                    it.setId(rs.getLong("id"));
                    it.setOrderId(rs.getLong("order_id"));
                    it.setProductId(rs.getLong("product_id"));
                    it.setProductName(rs.getString("product_name"));
                    it.setUnitPrice(rs.getBigDecimal("unit_price"));
                    it.setQuantity(rs.getInt("quantity"));
                    it.setSubtotal(rs.getBigDecimal("subtotal"));
                    list.add(it);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询订单明细失败", e);
        }
        return list;
    }
}
