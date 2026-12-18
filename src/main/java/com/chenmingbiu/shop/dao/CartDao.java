package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.CartItem;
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
 * 购物车表 JDBC 访问对象。查询时联表带出商品名称/价格/库存/状态。
 */
@Repository
public class CartDao {

    private static final String SELECT_BASE =
            "SELECT ci.id, ci.user_id, ci.product_id, ci.quantity, "
                    + "p.name AS product_name, p.price, p.stock, p.image_url, p.status AS product_status "
                    + "FROM cart_items ci JOIN products p ON ci.product_id = p.id ";

    private final DataSource dataSource;

    public CartDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 某用户的购物车（含商品信息），按加入先后排序 */
    public List<CartItem> findByUser(long userId) {
        String sql = SELECT_BASE + "WHERE ci.user_id = ? ORDER BY ci.id ASC";
        List<CartItem> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询购物车失败", e);
        }
        return list;
    }

    /** 某用户购物车中的某商品（仅取购物车自身字段） */
    public Optional<CartItem> findByUserAndProduct(long userId, long productId) {
        String sql = "SELECT id, user_id, product_id, quantity FROM cart_items WHERE user_id = ? AND product_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapBasic(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询购物车条目失败", e);
        }
    }

    /** 按条目 ID 取且校验归属某用户（防止越权改别人的购物车） */
    public Optional<CartItem> findByIdAndUser(long id, long userId) {
        String sql = "SELECT id, user_id, product_id, quantity FROM cart_items WHERE id = ? AND user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapBasic(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询购物车条目失败", e);
        }
    }

    /** 新增购物车条目，返回自增主键 */
    public long insert(long userId, long productId, int quantity) {
        String sql = "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new SQLException("INSERT 未返回自增主键");
        } catch (SQLException e) {
            throw new DataAccessException("加入购物车失败", e);
        }
    }

    /** 修改条目数量（限定该用户自己的条目） */
    public boolean updateQuantity(long id, long userId, int quantity) {
        String sql = "UPDATE cart_items SET quantity = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, id);
            ps.setLong(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("修改购物车数量失败", e);
        }
    }

    /** 删除条目（限定该用户自己的条目） */
    public boolean deleteByIdAndUser(long id, long userId) {
        String sql = "DELETE FROM cart_items WHERE id = ? AND user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("删除购物车条目失败", e);
        }
    }

    /** 下单事务内：清空该用户购物车（使用外部传入的连接） */
    public void deleteByUser(Connection conn, long userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM cart_items WHERE user_id = ?")) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    /** ResultSet → CartItem（含联表商品字段） */
    private static CartItem mapRow(ResultSet rs) throws SQLException {
        CartItem c = new CartItem();
        c.setId(rs.getLong("id"));
        c.setUserId(rs.getLong("user_id"));
        c.setProductId(rs.getLong("product_id"));
        c.setQuantity(rs.getInt("quantity"));
        c.setProductName(rs.getString("product_name"));
        c.setPrice(rs.getBigDecimal("price"));
        c.setStock(rs.getInt("stock"));
        c.setImageUrl(rs.getString("image_url"));
        c.setProductStatus(rs.getString("product_status"));
        return c;
    }

    /** 仅取购物车自身字段的映射 */
    private static CartItem mapBasic(ResultSet rs) throws SQLException {
        CartItem c = new CartItem();
        c.setId(rs.getLong("id"));
        c.setUserId(rs.getLong("user_id"));
        c.setProductId(rs.getLong("product_id"));
        c.setQuantity(rs.getInt("quantity"));
        return c;
    }
}
