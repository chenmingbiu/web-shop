<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>订单详情 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<fmt:setLocale value="zh_CN"/>

<main class="container">
    <p class="breadcrumb"><a href="${pageContext.request.contextPath}/orders">我的订单</a> / 订单详情</p>
    <h1 class="page-title">订单详情</h1>

    <c:if test="${not empty sessionScope.flash}">
        <p class="alert alert-success"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p class="alert alert-error"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <section class="card">
        <dl class="profile-list">
            <dt>订单号</dt>
            <dd>${order.orderNo}</dd>
            <dt>订单状态</dt>
            <dd><span class="badge badge-${order.status}">${order.statusText}</span></dd>
            <dt>下单时间</dt>
            <dd><fmt:formatDate value="${order.createdAt}" pattern="yyyy-MM-dd HH:mm:ss"/></dd>
            <c:if test="${not empty order.paidAt}">
                <dt>付款时间</dt>
                <dd><fmt:formatDate value="${order.paidAt}" pattern="yyyy-MM-dd HH:mm:ss"/></dd>
            </c:if>
            <c:if test="${not empty order.shippedAt}">
                <dt>发货时间</dt>
                <dd><fmt:formatDate value="${order.shippedAt}" pattern="yyyy-MM-dd HH:mm:ss"/></dd>
            </c:if>
            <dt>收货信息</dt>
            <dd><c:out value="${order.receiver}"/>　<c:out value="${order.phone}"/><br><c:out value="${order.address}"/></dd>
            <c:if test="${not empty payment}">
                <dt>支付流水</dt>
                <dd>${payment.paymentNo}（${payment.method}，¥<fmt:formatNumber value="${payment.amount}" pattern="0.00"/>）</dd>
            </c:if>
        </dl>
    </section>

    <div class="card table-card">
        <table class="table">
            <thead>
            <tr>
                <th>商品</th>
                <th class="num">单价</th>
                <th class="num">数量</th>
                <th class="num">小计</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="it" items="${items}">
                <tr>
                    <td><c:out value="${it.productName}"/></td>
                    <td class="num">¥<fmt:formatNumber value="${it.unitPrice}" pattern="0.00"/></td>
                    <td class="num">${it.quantity}</td>
                    <td class="num">¥<fmt:formatNumber value="${it.subtotal}" pattern="0.00"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="summary-bar">
        <span>订单总额：<span class="total-amount">¥<fmt:formatNumber value="${order.totalAmount}" pattern="0.00"/></span></span>
    </div>

    <div class="summary-bar">
        <c:if test="${order.pendingPayment}">
            <form class="inline-form" method="post" action="${pageContext.request.contextPath}/orders/pay">
                <input type="hidden" name="orderId" value="${order.id}">
                <input type="hidden" name="method" value="mock">
                <button type="submit" class="btn btn-primary">立即支付（模拟支付）</button>
            </form>
        </c:if>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/orders">返回订单列表</a>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
