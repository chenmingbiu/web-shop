<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="site-header">
    <div class="container nav">
        <a class="brand" href="${pageContext.request.contextPath}/">web-shop</a>
        <nav class="nav-links">
            <a href="${pageContext.request.contextPath}/products">全部商品</a>
            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <span class="welcome">你好，<c:out value="${sessionScope.loginUser.username}"/></span>
                    <a href="${pageContext.request.contextPath}/cart">购物车</a>
                    <a href="${pageContext.request.contextPath}/orders">我的订单</a>
                    <a href="${pageContext.request.contextPath}/account/profile">我的账户</a>
                    <c:if test="${sessionScope.loginUser.admin}">
                        <a href="${pageContext.request.contextPath}/admin/">管理后台</a>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/auth/logout">退出登录</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/auth/login">登录</a>
                    <a href="${pageContext.request.contextPath}/auth/register">注册</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>
