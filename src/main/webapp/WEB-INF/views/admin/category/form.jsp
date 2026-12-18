<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>编辑分类 · 管理后台 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container">
    <h1 class="page-title">编辑分类</h1>
    <jsp:include page="/WEB-INF/views/admin/nav.jsp"/>

    <c:if test="${not empty error}">
        <p class="alert alert-error" style="margin-top:16px"><c:out value="${error}"/></p>
    </c:if>

    <section class="card" style="margin-top:16px;max-width:520px">
        <form class="form" method="post" action="${pageContext.request.contextPath}/admin/categories/save">
            <input type="hidden" name="id" value="${category.id}">
            <label>分类名称
                <input type="text" name="name" value="<c:out value='${category.name}'/>" required maxlength="50">
            </label>
            <label>排序号（数字越小越靠前）
                <input type="number" name="sortOrder" value="${category.sortOrder}" step="1">
            </label>
            <div class="form-actions">
                <button type="submit" class="btn btn-primary">保存</button>
                <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/categories">返回列表</a>
            </div>
        </form>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
