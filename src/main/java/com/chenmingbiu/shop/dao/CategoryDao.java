package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.Category;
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
 * 分类表 JDBC 访问对象。
 */
@Repository
public class CategoryDao {

    private static final String SELECT_WITH_COUNT =
            "SELECT c.id, c.name, c.sort_order, COUNT(p.id) AS product_count "
                    + "FROM categories c LEFT JOIN products p ON p.category_id = c.id ";

    private final DataSource dataSource;

    public CategoryDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 全部分类（按排序号升序），带每类商品数 */
    public List<Category> findAll() {
        String sql = SELECT_WITH_COUNT
                + "GROUP BY c.id, c.name, c.sort_order ORDER BY c.sort_order ASC, c.id ASC";
        List<Category> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询分类列表失败", e);
        }
        return list;
    }

    /** 按 ID 查分类（含商品数） */
    public Optional<Category> findById(long id) {
        String sql = SELECT_WITH_COUNT + "WHERE c.id = ? GROUP BY c.id, c.name, c.sort_order";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询分类失败", e);
        }
    }

    /** 是否已存在同名分类 */
    public boolean existsByName(String name) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM categories WHERE name = ? LIMIT 1")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询分类名称失败", e);
        }
    }

    /** 除指定分类外是否还有同名分类（编辑时用） */
    public boolean existsByNameExceptId(String name, long excludeId) {
        String sql = "SELECT 1 FROM categories WHERE name = ? AND id <> ? LIMIT 1";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setLong(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询分类名称失败", e);
        }
    }

    /** 新增分类，回填自增主键 */
    public long insert(Category category) {
        String sql = "INSERT INTO categories (name, sort_order) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getName());
            ps.setInt(2, category.getSortOrder());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    category.setId(id);
                    return id;
                }
            }
            throw new SQLException("INSERT 未返回自增主键");
        } catch (SQLException e) {
            throw new DataAccessException("新增分类失败", e);
        }
    }

    /** 修改分类名称与排序号 */
    public boolean update(Category category) {
        String sql = "UPDATE categories SET name = ?, sort_order = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.setInt(2, category.getSortOrder());
            ps.setLong(3, category.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("修改分类失败", e);
        }
    }

    /** 删除分类 */
    public boolean deleteById(long id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM categories WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("删除分类失败", e);
        }
    }

    /** ResultSet → Category 映射 */
    private static Category mapRow(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        c.setSortOrder(rs.getInt("sort_order"));
        c.setProductCount(rs.getLong("product_count"));
        return c;
    }
}
