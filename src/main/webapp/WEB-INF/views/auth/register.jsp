<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>注册 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container auth-page">
    <section class="card auth-card">
        <h1>注册新账号</h1>

        <c:if test="${not empty error}">
            <p class="alert alert-error"><c:out value="${error}"/></p>
        </c:if>

        <form class="form" method="post" action="${pageContext.request.contextPath}/auth/register">
            <label>用户名
                <input type="text" name="username" value="<c:out value='${username}'/>" required maxlength="20"
                       placeholder="3–20 位字母、数字或下划线" autocomplete="username" autofocus>
            </label>
            <label>邮箱
                <input type="email" name="email" value="<c:out value='${email}'/>" required maxlength="120"
                       placeholder="用于接收订单与发货通知" autocomplete="email">
            </label>
            <label>密码
                <input type="password" name="password" required maxlength="32"
                       placeholder="6–32 位，须包含字母和数字" autocomplete="new-password">
            </label>
            <label>确认密码
                <input type="password" name="confirmPassword" required maxlength="32" autocomplete="new-password">
            </label>
            <button type="submit" class="btn btn-primary btn-block">注 册</button>
        </form>

        <p class="muted">已有账号？<a href="${pageContext.request.contextPath}/auth/login">去登录</a></p>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
