<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>管理后台 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container">
    <h1 class="page-title">管理后台</h1>
    <jsp:include page="/WEB-INF/views/admin/nav.jsp"/>

    <div class="admin-cards">
        <a class="card admin-card" href="${pageContext.request.contextPath}/admin/products">
            <h3>商品管理</h3>
            <p class="muted">浏览、搜索、新增、修改、上下架与删除商品</p>
        </a>
        <a class="card admin-card" href="${pageContext.request.contextPath}/admin/categories">
            <h3>分类管理</h3>
            <p class="muted">维护商品分类与排序</p>
        </a>
        <a class="card admin-card" href="${pageContext.request.contextPath}/admin/orders">
            <h3>订单管理</h3>
            <p class="muted">查询订单、发货并发送通知邮件、取消订单回补库存</p>
        </a>
        <a class="card admin-card" href="${pageContext.request.contextPath}/admin/reports">
            <h3>销售报表</h3>
            <p class="muted">销售额、趋势、销量排行与分类占比</p>
        </a>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
