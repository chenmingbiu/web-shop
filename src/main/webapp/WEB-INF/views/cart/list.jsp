<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>购物车 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<fmt:setLocale value="zh_CN"/>

<main class="container">
    <h1 class="page-title">购物车</h1>

    <c:if test="${not empty sessionScope.flash}">
        <p class="alert alert-success"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p class="alert alert-error"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <c:choose>
        <c:when test="${empty items}">
            <div class="card empty-state">
                <p>购物车还是空的。</p>
                <p><a class="btn btn-primary" href="${pageContext.request.contextPath}/products">去逛逛</a></p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card table-card">
                <table class="table">
                    <thead>
                    <tr>
                        <th>商品</th>
                        <th class="num">单价</th>
                        <th>数量</th>
                        <th class="num">小计</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="item" items="${items}">
                        <tr>
                            <td>
                                <div class="cart-product">
                                    <c:if test="${not empty item.imageUrl}">
                                        <img class="thumb-sm"
                                             src="${pageContext.request.contextPath}/${item.imageUrl}" alt="">
                                    </c:if>
                                    <div>
                                        <a href="${pageContext.request.contextPath}/products/detail?id=${item.productId}"><c:out
                                                value="${item.productName}"/></a>
                                        <c:if test="${not item.onSale}">
                                            <span class="badge badge-off">已下架</span>
                                        </c:if>
                                        <c:if test="${item.onSale and not item.stockEnough}">
                                            <span class="badge badge-warn">库存仅剩 ${item.stock} 件</span>
                                        </c:if>
                                    </div>
                                </div>
                            </td>
                            <td class="num">¥<fmt:formatNumber value="${item.price}" pattern="0.00"/></td>
                            <td>
                                <form class="inline-form qty-form" method="post"
                                      action="${pageContext.request.contextPath}/cart/update">
                                    <input type="hidden" name="itemId" value="${item.id}">
                                    <input class="qty-input" type="number" name="quantity" value="${item.quantity}"
                                           min="1" max="${item.stock}" required>
                                    <button type="submit" class="btn btn-outline btn-sm">更新</button>
                                </form>
                            </td>
                            <td class="num">¥<fmt:formatNumber value="${item.subtotal}" pattern="0.00"/></td>
                            <td>
                                <form class="inline-form" method="post"
                                      action="${pageContext.request.contextPath}/cart/remove">
                                    <input type="hidden" name="itemId" value="${item.id}">
                                    <button type="submit" class="btn btn-danger btn-sm">删除</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <div class="summary-bar">
                <span class="muted">共 ${fn:length(items)} 种商品</span>
                <span>合计：<span class="total-amount">¥<fmt:formatNumber value="${total}" pattern="0.00"/></span></span>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/checkout">去结算</a>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
