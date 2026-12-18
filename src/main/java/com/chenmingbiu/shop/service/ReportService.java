package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.ReportDao;
import com.chenmingbiu.shop.model.DailySales;
import com.chenmingbiu.shop.model.ReportData;
import com.chenmingbiu.shop.model.StatusStat;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 销售统计报表：汇总卡片 + 近 7 天销售趋势 + 商品销量 Top 5 + 分类销售额占比 + 订单状态分布。
 */
@Service
public class ReportService {

    private static final int TREND_DAYS = 7;

    private static final List<String> STATUS_ORDER = Arrays.asList(
            "pending_payment", "paid", "shipped", "completed", "cancelled");
    private static final List<String> STATUS_LABELS = Arrays.asList(
            "待付款", "已付款", "已发货", "已完成", "已取消");

    private final ReportDao reportDao;

    public ReportService(ReportDao reportDao) {
        this.reportDao = reportDao;
    }

    /** 汇总生成报表数据：指标卡 + 近 7 天趋势 + Top5 + 分类占比 + 状态分布 */
    public ReportData buildReport() {
        ReportData data = new ReportData();

        BigDecimal totalSales = reportDao.sumEffectiveSales();
        long paidOrders = reportDao.countEffectiveOrders();
        data.setTotalSales(totalSales);
        data.setOrderCount(reportDao.countAllOrders());
        data.setPaidOrderCount(paidOrders);
        data.setTotalQuantitySold(reportDao.sumQuantitySold());
        data.setAvgOrderValue(paidOrders == 0
                ? BigDecimal.ZERO
                : totalSales.divide(BigDecimal.valueOf(paidOrders), 2, RoundingMode.HALF_UP));

        // 近 7 天每日销售额，没有销售的日期补 0
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(TREND_DAYS - 1);
        Map<LocalDate, BigDecimal> byDay = reportDao.dailySales(from);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        List<DailySales> daily = new ArrayList<>();
        for (int i = 0; i < TREND_DAYS; i++) {
            LocalDate d = from.plusDays(i);
            daily.add(new DailySales(d.format(fmt), byDay.getOrDefault(d, BigDecimal.ZERO)));
        }
        data.setDailySales(daily);

        data.setTopProducts(reportDao.topProducts(5));
        data.setCategorySales(reportDao.categorySales());

        Map<String, Long> counts = reportDao.statusCounts();
        List<StatusStat> stats = new ArrayList<>();
        for (int i = 0; i < STATUS_ORDER.size(); i++) {
            String status = STATUS_ORDER.get(i);
            stats.add(new StatusStat(status, STATUS_LABELS.get(i), counts.getOrDefault(status, 0L)));
        }
        data.setStatusStats(stats);

        return data;
    }
}
