<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>销售统计报表 · 管理后台 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<fmt:setLocale value="zh_CN"/>

<main class="container">
    <h1 class="page-title">销售统计报表</h1>
    <jsp:include page="/WEB-INF/views/admin/nav.jsp"/>

    <div class="metric-grid">
        <div class="metric">
            <div class="label">有效销售额（元）</div>
            <div class="value">¥<fmt:formatNumber value="${report.totalSales}" pattern="0.00"/></div>
        </div>
        <div class="metric">
            <div class="label">有效订单数（已付款及以上）</div>
            <div class="value">${report.paidOrderCount} <small>/ 全部 ${report.orderCount} 单</small></div>
        </div>
        <div class="metric">
            <div class="label">客单价（元）</div>
            <div class="value">¥<fmt:formatNumber value="${report.avgOrderValue}" pattern="0.00"/></div>
        </div>
        <div class="metric">
            <div class="label">已售商品件数</div>
            <div class="value">${report.totalQuantitySold}</div>
        </div>
    </div>

    <div class="chart-grid">
        <div class="chart-card" style="grid-column: 1 / -1">
            <h3>近 7 天销售趋势（元）</h3>
            <div class="chart-box"><canvas id="salesTrendChart"></canvas></div>
        </div>
        <div class="chart-card">
            <h3>商品销量 Top 5（件）</h3>
            <div class="chart-box"><canvas id="topProductsChart"></canvas></div>
        </div>
        <div class="chart-card">
            <h3>分类销售额占比</h3>
            <div class="chart-box"><canvas id="categoryChart"></canvas></div>
        </div>
    </div>

    <div class="chart-grid">
        <div class="chart-card">
            <h3>商品销量 Top 5 明细</h3>
            <table class="table">
                <thead>
                <tr>
                    <th>排名</th>
                    <th>商品</th>
                    <th class="num">销量（件）</th>
                    <th class="num">销售额（元）</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="p" items="${report.topProducts}" varStatus="st">
                    <tr>
                        <td>${st.index + 1}</td>
                        <td><c:out value="${p.productName}"/></td>
                        <td class="num">${p.quantity}</td>
                        <td class="num"><fmt:formatNumber value="${p.amount}" pattern="0.00"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty report.topProducts}">
                    <tr>
                        <td colspan="4" class="muted" style="text-align:center;padding:18px">暂无销售数据</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
        <div class="chart-card">
            <h3>订单状态分布</h3>
            <table class="table">
                <thead>
                <tr>
                    <th>状态</th>
                    <th class="num">订单数</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="s" items="${report.statusStats}">
                    <tr>
                        <td><span class="badge badge-${s.status}">${s.label}</span></td>
                        <td class="num">${s.count}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <p class="muted" style="margin:10px 0 0">
                统计口径：销售额与销量只计入已付款 / 已发货 / 已完成的订单；近 7 天趋势按付款日期（paid_at）统计。
            </p>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

<script src="${pageContext.request.contextPath}/static/js/chart.umd.min.js"></script>
<script>
    (function () {
        if (typeof Chart === 'undefined') {
            return;
        }

        var dailyLabels = ${dailyLabelsJson};
        var dailyValues = ${dailyValuesJson};
        new Chart(document.getElementById('salesTrendChart'), {
            type: 'line',
            data: {
                labels: dailyLabels,
                datasets: [{
                    label: '销售额（元）', data: dailyValues,
                    borderColor: '#0f6b5c', backgroundColor: 'rgba(15,107,92,.12)',
                    fill: true, tension: .3, pointRadius: 4, pointBackgroundColor: '#0f6b5c'
                }]
            },
            options: {
                responsive: true, maintainAspectRatio: false,
                plugins: {legend: {display: false}},
                scales: {y: {beginAtZero: true, ticks: {precision: 0}}}
            }
        });

        var topLabels = ${topLabelsJson};
        var topValues = ${topValuesJson};
        new Chart(document.getElementById('topProductsChart'), {
            type: 'bar',
            data: {
                labels: topLabels,
                datasets: [{label: '销量（件）', data: topValues, backgroundColor: '#14b8a6', borderRadius: 4}]
            },
            options: {
                indexAxis: 'y', responsive: true, maintainAspectRatio: false,
                plugins: {legend: {display: false}},
                scales: {x: {beginAtZero: true, ticks: {precision: 0}}}
            }
        });

        var catLabels = ${catLabelsJson};
        var catValues = ${catValuesJson};
        new Chart(document.getElementById('categoryChart'), {
            type: 'doughnut',
            data: {
                labels: catLabels,
                datasets: [{
                    data: catValues,
                    backgroundColor: ['#0f6b5c', '#14b8a6', '#38bdf8', '#f59e0b', '#a78bfa', '#f472b6', '#94a3b8']
                }]
            },
            options: {responsive: true, maintainAspectRatio: false, plugins: {legend: {position: 'bottom'}}}
        });
    })();
</script>
</body>
</html>
