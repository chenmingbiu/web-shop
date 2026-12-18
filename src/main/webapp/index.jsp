<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>web-shop · 在线购物网站</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container">
    <section class="hero">
        <h1>web-shop 在线购物网站</h1>
        <c:choose>
            <c:when test="${not empty sessionScope.loginUser}">
                <p>欢迎回来，<c:out value="${sessionScope.loginUser.username}"/>！商品浏览与购物功能即将上线。</p>
            </c:when>
            <c:otherwise>
                <p>请先 <a href="${pageContext.request.contextPath}/auth/login">登录</a>
                    或 <a href="${pageContext.request.contextPath}/auth/register">注册</a>。</p>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
