<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的订单 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<fmt:setLocale value="zh_CN"/>

<main class="container">
    <h1 class="page-title">我的订单</h1>

    <c:if test="${not empty sessionScope.flash}">
        <p class="alert alert-success"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p class="alert alert-error"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="card empty-state">
                <p>还没有订单。</p>
                <p><a class="btn btn-primary" href="${pageContext.request.contextPath}/products">去逛逛</a></p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card table-card">
                <table class="table">
                    <thead>
                    <tr>
                        <th>订单号</th>
                        <th>下单时间</th>
                        <th class="num">金额</th>
                        <th>状态</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="o" items="${orders}">
                        <tr>
                            <td>${o.orderNo}</td>
                            <td><fmt:formatDate value="${o.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                            <td class="num">¥<fmt:formatNumber value="${o.totalAmount}" pattern="0.00"/></td>
                            <td><span class="badge badge-${o.status}">${o.statusText}</span></td>
                            <td>
                                <a class="btn btn-outline btn-sm"
                                   href="${pageContext.request.contextPath}/orders/detail?id=${o.id}">查看详情</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
