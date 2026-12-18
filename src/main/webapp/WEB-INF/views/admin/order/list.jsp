<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>订单管理 · 管理后台 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<fmt:setLocale value="zh_CN"/>

<main class="container">
    <h1 class="page-title">订单管理</h1>
    <jsp:include page="/WEB-INF/views/admin/nav.jsp"/>

    <c:if test="${not empty sessionScope.flash}">
        <p class="alert alert-success" style="margin-top:16px"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p class="alert alert-error" style="margin-top:16px"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <form class="search-bar" method="get" action="${pageContext.request.contextPath}/admin/orders" style="margin-top:16px">
        <input type="text" name="keyword" value="<c:out value='${query.keyword}'/>" placeholder="订单号 / 收货人 / 用户名">
        <select name="status">
            <option value="">全部状态</option>
            <option value="pending_payment" ${query.status eq 'pending_payment' ? 'selected' : ''}>待付款</option>
            <option value="paid" ${query.status eq 'paid' ? 'selected' : ''}>已付款</option>
            <option value="shipped" ${query.status eq 'shipped' ? 'selected' : ''}>已发货</option>
            <option value="completed" ${query.status eq 'completed' ? 'selected' : ''}>已完成</option>
            <option value="cancelled" ${query.status eq 'cancelled' ? 'selected' : ''}>已取消</option>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">筛选</button>
        <a href="${pageContext.request.contextPath}/admin/orders" class="muted">重置</a>
    </form>

    <div class="card table-card">
        <table class="table">
            <thead>
            <tr>
                <th>订单号</th>
                <th>下单用户</th>
                <th>收货人</th>
                <th>下单时间</th>
                <th class="num">金额</th>
                <th>状态</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="o" items="${pageResult.items}">
                <tr>
                    <td>${o.orderNo}</td>
                    <td><c:out value="${o.username}"/></td>
                    <td><c:out value="${o.receiver}"/></td>
                    <td><fmt:formatDate value="${o.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                    <td class="num">¥<fmt:formatNumber value="${o.totalAmount}" pattern="0.00"/></td>
                    <td><span class="badge badge-${o.status}">${o.statusText}</span></td>
                    <td>
                        <a class="btn btn-outline btn-sm"
                           href="${pageContext.request.contextPath}/admin/orders/detail?id=${o.id}">查看</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty pageResult.items}">
                <tr>
                    <td colspan="7" class="muted" style="text-align:center;padding:28px">没有符合条件的订单</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>

    <c:if test="${pageResult.totalPages > 1}">
        <nav class="pagination">
            <c:url var="prevUrl" value="/admin/orders">
                <c:param name="keyword" value="${query.keyword}"/>
                <c:param name="status" value="${query.status}"/>
                <c:param name="page" value="${pageResult.page - 1}"/>
            </c:url>
            <c:url var="nextUrl" value="/admin/orders">
                <c:param name="keyword" value="${query.keyword}"/>
                <c:param name="status" value="${query.status}"/>
                <c:param name="page" value="${pageResult.page + 1}"/>
            </c:url>
            <c:if test="${pageResult.hasPrev}"><a href="${prevUrl}">上一页</a></c:if>
            <span class="current">第 ${pageResult.page} / ${pageResult.totalPages} 页（共 ${pageResult.total} 条）</span>
            <c:if test="${pageResult.hasNext}"><a href="${nextUrl}">下一页</a></c:if>
        </nav>
    </c:if>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
