<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${product.name}"/> · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<fmt:setLocale value="zh_CN"/>

<main class="container">
    <p class="breadcrumb">
        <a href="${pageContext.request.contextPath}/products">全部商品</a> /
        <a href="${pageContext.request.contextPath}/products?categoryId=${product.categoryId}"><c:out value="${product.categoryName}"/></a> /
        <c:out value="${product.name}"/>
    </p>

    <div class="detail-wrap">
        <div>
            <c:choose>
                <c:when test="${not empty product.imageUrl}">
                    <img class="detail-img" src="${pageContext.request.contextPath}/${product.imageUrl}"
                         alt="<c:out value='${product.name}'/>">
                </c:when>
                <c:otherwise>
                    <div class="detail-img detail-img-empty">暂无图片</div>
                </c:otherwise>
            </c:choose>
        </div>

        <section class="detail-info card">
            <h1><c:out value="${product.name}"/></h1>
            <p class="detail-meta">
                分类：<c:out value="${product.categoryName}"/>
                &nbsp;·&nbsp;
                上架时间：<fmt:formatDate value="${product.createdAt}" pattern="yyyy-MM-dd"/>
            </p>
            <div class="detail-price">¥<fmt:formatNumber value="${product.price}" pattern="0.00"/></div>
            <p>
                <c:choose>
                    <c:when test="${product.stock > 0}">
                        <span class="badge badge-ok">有货</span> 库存 <strong>${product.stock}</strong> 件
                    </c:when>
                    <c:otherwise>
                        <span class="badge badge-off">暂时售罄</span>
                    </c:otherwise>
                </c:choose>
            </p>

            <c:if test="${product.stock > 0}">
                <c:choose>
                    <c:when test="${empty sessionScope.loginUser}">
                        <c:url var="loginUrl" value="/auth/login">
                            <c:param name="redirect" value="/products/detail?id=${product.id}"/>
                        </c:url>
                        <p><a class="btn btn-primary" href="${loginUrl}">登录后购买</a></p>
                    </c:when>
                    <c:otherwise>
                        <form class="add-cart-form" method="post"
                              action="${pageContext.request.contextPath}/cart/add">
                            <input type="hidden" name="productId" value="${product.id}">
                            <label>数量
                                <input type="number" name="quantity" value="1" min="1" max="${product.stock}" required>
                            </label>
                            <button type="submit" class="btn btn-primary">加入购物车</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </c:if>

            <hr class="divider">
            <h3 class="sub-title">商品介绍</h3>
            <p class="detail-desc"><c:out value="${product.description}"/></p>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
