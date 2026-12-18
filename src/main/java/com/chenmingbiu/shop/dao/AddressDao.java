package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.Address;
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
 * 收货地址表 JDBC 访问对象。
 */
@Repository
public class AddressDao {

    private static final String COLUMNS =
            "id, user_id, receiver, phone, province, city, detail, is_default, created_at";

    private final DataSource dataSource;

    public AddressDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 某用户的全部地址：默认地址在前，其余按创建先后 */
    public List<Address> findByUser(long userId) {
        String sql = "SELECT " + COLUMNS + " FROM addresses WHERE user_id = ? ORDER BY is_default DESC, id ASC";
        List<Address> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询收货地址失败", e);
        }
        return list;
    }

    /** 按 ID 取地址并校验归属用户（防越权） */
    public Optional<Address> findByIdAndUser(long id, long userId) {
        String sql = "SELECT " + COLUMNS + " FROM addresses WHERE id = ? AND user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询收货地址失败", e);
        }
    }

    /** 新增收货地址，回填自增主键 */
    public long insert(Address a) {
        String sql = "INSERT INTO addresses (user_id, receiver, phone, province, city, detail, is_default) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getUserId());
            ps.setString(2, a.getReceiver());
            ps.setString(3, a.getPhone());
            ps.setString(4, a.getProvince());
            ps.setString(5, a.getCity());
            ps.setString(6, a.getDetail());
            ps.setBoolean(7, a.isDefaultAddress());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    a.setId(id);
                    return id;
                }
            }
            throw new SQLException("INSERT 未返回自增主键");
        } catch (SQLException e) {
            throw new DataAccessException("保存收货地址失败", e);
        }
    }

    /** ResultSet → Address 映射 */
    private static Address mapRow(ResultSet rs) throws SQLException {
        Address a = new Address();
        a.setId(rs.getLong("id"));
        a.setUserId(rs.getLong("user_id"));
        a.setReceiver(rs.getString("receiver"));
        a.setPhone(rs.getString("phone"));
        a.setProvince(rs.getString("province"));
        a.setCity(rs.getString("city"));
        a.setDetail(rs.getString("detail"));
        a.setDefaultAddress(rs.getBoolean("is_default"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        return a;
    }
}
