<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的账户 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<fmt:setLocale value="zh_CN"/>

<main class="container">
    <h1 class="page-title">我的账户</h1>
    <section class="card">
        <dl class="profile-list">
            <dt>用户名</dt>
            <dd><c:out value="${sessionScope.loginUser.username}"/></dd>
            <dt>邮箱</dt>
            <dd><c:out value="${sessionScope.loginUser.email}"/></dd>
            <dt>角色</dt>
            <dd>
                <c:choose>
                    <c:when test="${sessionScope.loginUser.admin}">管理员</c:when>
                    <c:otherwise>顾客</c:otherwise>
                </c:choose>
            </dd>
            <dt>注册时间</dt>
            <dd><fmt:formatDate value="${sessionScope.loginUser.createdAt}" pattern="yyyy-MM-dd HH:mm"/></dd>
        </dl>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
