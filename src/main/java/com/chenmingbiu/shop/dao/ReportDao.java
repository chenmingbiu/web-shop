package com.chenmingbiu.shop.dao;

import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.model.CategorySales;
import com.chenmingbiu.shop.model.ProductSales;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 销售报表统计查询（聚合 SQL 全部走 PreparedStatement）。
 * “有效销售额”口径：状态为 paid / shipped / completed 的订单（已付款、已发货、已完成），
 * 不含待付款与已取消。
 */
@Repository
public class ReportDao {

    private static final String EFFECTIVE_STATUSES = "('paid','shipped','completed')";

    private final DataSource dataSource;

    public ReportDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 有效销售额合计 */
    public BigDecimal sumEffectiveSales() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status IN " + EFFECTIVE_STATUSES;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new DataAccessException("统计销售额失败", e);
        }
    }

    /** 全部订单数 */
    public long countAllOrders() {
        return singleLong("SELECT COUNT(*) FROM orders", "统计订单总数失败");
    }

    /** 有效订单数（已付款及以上） */
    public long countEffectiveOrders() {
        return singleLong("SELECT COUNT(*) FROM orders WHERE status IN " + EFFECTIVE_STATUSES, "统计有效订单数失败");
    }

    /** 已售商品件数（有效订单的明细数量合计） */
    public long sumQuantitySold() {
        String sql = "SELECT COALESCE(SUM(oi.quantity), 0) FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.id WHERE o.status IN " + EFFECTIVE_STATUSES;
        return singleLong(sql, "统计销售件数失败");
    }

    /** 自 from 起每日销售额（按付款日期 paid_at 分组） */
    public Map<LocalDate, BigDecimal> dailySales(LocalDate from) {
        Map<LocalDate, BigDecimal> map = new HashMap<>();
        String sql = "SELECT DATE(paid_at) AS d, SUM(total_amount) AS amt FROM orders "
                + "WHERE status IN " + EFFECTIVE_STATUSES + " AND paid_at IS NOT NULL AND paid_at >= ? "
                + "GROUP BY DATE(paid_at)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getDate("d").toLocalDate(), rs.getBigDecimal("amt"));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计日销售趋势失败", e);
        }
        return map;
    }

    /** 商品销量 Top N（按销售数量降序） */
    public List<ProductSales> topProducts(int limit) {
        String sql = "SELECT oi.product_name, SUM(oi.quantity) AS qty, SUM(oi.subtotal) AS amt "
                + "FROM order_items oi JOIN orders o ON oi.order_id = o.id "
                + "WHERE o.status IN " + EFFECTIVE_STATUSES + " "
                + "GROUP BY oi.product_name ORDER BY qty DESC, amt DESC LIMIT ?";
        List<ProductSales> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductSales(rs.getString("product_name"), rs.getLong("qty"), rs.getBigDecimal("amt")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计商品销量排行失败", e);
        }
        return list;
    }

    /** 各分类销售额 */
    public List<CategorySales> categorySales() {
        String sql = "SELECT COALESCE(c.name, '其他（已删除商品）') AS cname, SUM(oi.subtotal) AS amt "
                + "FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.id "
                + "LEFT JOIN products p ON oi.product_id = p.id "
                + "LEFT JOIN categories c ON p.category_id = c.id "
                + "WHERE o.status IN " + EFFECTIVE_STATUSES + " "
                + "GROUP BY c.name ORDER BY amt DESC";
        List<CategorySales> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new CategorySales(rs.getString("cname"), rs.getBigDecimal("amt")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计分类销售额失败", e);
        }
        return list;
    }

    /** 各订单状态的订单数 */
    public Map<String, Long> statusCounts() {
        Map<String, Long> map = new LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) AS cnt FROM orders GROUP BY status";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("status"), rs.getLong("cnt"));
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计订单状态分布失败", e);
        }
        return map;
    }

    /** 执行只返回一个 long 的统计 SQL */
    private long singleLong(String sql, String errorMessage) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new DataAccessException(errorMessage, e);
        }
    }
}
