<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container auth-page">
    <section class="card auth-card">
        <h1>登录</h1>

        <c:if test="${not empty sessionScope.flash}">
            <p class="alert alert-success"><c:out value="${sessionScope.flash}"/></p>
            <c:remove var="flash" scope="session"/>
        </c:if>
        <c:if test="${not empty error}">
            <p class="alert alert-error"><c:out value="${error}"/></p>
        </c:if>

        <form class="form" method="post" action="${pageContext.request.contextPath}/auth/login">
            <input type="hidden" name="redirect" value="<c:out value='${param.redirect}'/>">
            <label>用户名 / 邮箱
                <input type="text" name="account" value="<c:out value='${account}'/>" required maxlength="120"
                       autocomplete="username" autofocus>
            </label>
            <label>密码
                <input type="password" name="password" required maxlength="64" autocomplete="current-password">
            </label>
            <label class="checkbox">
                <input type="checkbox" name="remember" value="1" ${param.remember eq '1' ? 'checked' : ''}>
                记住我（14 天内免登录）
            </label>
            <button type="submit" class="btn btn-primary btn-block">登 录</button>
        </form>

        <p class="muted">还没有账号？<a href="${pageContext.request.contextPath}/auth/register">立即注册</a></p>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
