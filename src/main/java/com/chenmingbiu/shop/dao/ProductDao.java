package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.Product;
import com.chenmingbiu.shop.model.ProductQuery;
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
 * 商品表 JDBC 访问对象。
 * 动态查询条件全部用 PreparedStatement 占位绑定；排序字段走白名单映射，杜绝 SQL 注入。
 */
@Repository
public class ProductDao {

    private static final String SELECT_BASE =
            "SELECT p.id, p.category_id, c.name AS category_name, p.name, p.description, "
                    + "p.price, p.stock, p.image_url, p.status, p.created_at, p.updated_at "
                    + "FROM products p LEFT JOIN categories c ON p.category_id = c.id ";

    private final DataSource dataSource;

    public ProductDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 按条件分页查询（条件见 ProductQuery） */
    public List<Product> search(ProductQuery query) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(query, params);
        String sql = SELECT_BASE + where + orderBy(query.getSort()) + " LIMIT ?, ?";
        params.add(query.getOffset());
        params.add(query.getPageSize());

        List<Product> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询商品列表失败", e);
        }
        return list;
    }

    public long count(ProductQuery query) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(query, params);
        String sql = "SELECT COUNT(*) FROM products p " + where;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计商品数量失败", e);
        }
    }

    public Optional<Product> findById(long id) {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询商品失败", e);
        }
    }

    public long insert(Product p) {
        String sql = "INSERT INTO products (category_id, name, description, price, stock, image_url, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.getCategoryId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setBigDecimal(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.setString(6, p.getImageUrl());
            ps.setString(7, p.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    p.setId(id);
                    return id;
                }
            }
            throw new SQLException("INSERT 未返回自增主键");
        } catch (SQLException e) {
            throw new DataAccessException("新增商品失败", e);
        }
    }

    public boolean update(Product p) {
        String sql = "UPDATE products SET category_id = ?, name = ?, description = ?, price = ?, "
                + "stock = ?, image_url = ?, status = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, p.getCategoryId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setBigDecimal(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.setString(6, p.getImageUrl());
            ps.setString(7, p.getStatus());
            ps.setLong(8, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("修改商品失败", e);
        }
    }

    public boolean deleteById(long id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("删除商品失败", e);
        }
    }

    public boolean updateStatus(long id, String status) {
        String sql = "UPDATE products SET status = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("修改商品状态失败", e);
        }
    }

    /**
     * 下单事务内扣减库存：带「库存足够且上架」条件，返回 false 表示库存不足/已下架（需回滚）。
     * 行锁由 InnoDB 的 UPDATE 语句持有，天然原子，无需先查后改。
     */
    public boolean decreaseStock(Connection conn, long productId, int quantity) throws SQLException {
        String sql = "UPDATE products SET stock = stock - ? "
                + "WHERE id = ? AND stock >= ? AND status = 'on_sale'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        }
    }

    /** 取消订单事务内回补库存 */
    public boolean increaseStock(Connection conn, long productId, int quantity) throws SQLException {
        String sql = "UPDATE products SET stock = stock + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    /** 某分类下的商品数（分类删除前校验用） */
    public long countByCategory(long categoryId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM products WHERE category_id = ?")) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计分类商品数失败", e);
        }
    }

    private static String buildWhere(ProductQuery q, List<Object> params) {
        StringBuilder sb = new StringBuilder("WHERE 1 = 1 ");
        if (q.getKeyword() != null && !q.getKeyword().isBlank()) {
            sb.append("AND (p.name LIKE ? OR p.description LIKE ?) ");
            String like = "%" + q.getKeyword().trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (q.getCategoryId() != null) {
            sb.append("AND p.category_id = ? ");
            params.add(q.getCategoryId());
        }
        if (q.getStatus() != null && !q.getStatus().isBlank()) {
            sb.append("AND p.status = ? ");
            params.add(q.getStatus());
        }
        return sb.toString();
    }

    /** 排序白名单：外部传入的 sort 只能映射到固定 SQL 片段 */
    private static String orderBy(String sort) {
        if ("price_asc".equals(sort)) {
            return " ORDER BY p.price ASC, p.id ASC";
        }
        if ("price_desc".equals(sort)) {
            return " ORDER BY p.price DESC, p.id ASC";
        }
        if ("newest".equals(sort)) {
            return " ORDER BY p.created_at DESC, p.id DESC";
        }
        return " ORDER BY p.id ASC";
    }

    private static void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private static Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setCategoryId(rs.getLong("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStock(rs.getInt("stock"));
        p.setImageUrl(rs.getString("image_url"));
        p.setStatus(rs.getString("status"));
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        p.setCreatedAt(created);
        p.setUpdatedAt(updated);
        return p;
    }
}
