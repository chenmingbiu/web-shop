<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>分类管理 · 管理后台 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container">
    <h1 class="page-title">分类管理</h1>
    <jsp:include page="/WEB-INF/views/admin/nav.jsp"/>

    <c:if test="${not empty sessionScope.flash}">
        <p class="alert alert-success" style="margin-top:16px"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p class="alert alert-error" style="margin-top:16px"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>
    <c:if test="${not empty error}">
        <p class="alert alert-error" style="margin-top:16px"><c:out value="${error}"/></p>
    </c:if>

    <section class="card" style="margin-top:16px">
        <h3 class="sub-title">新增分类</h3>
        <form class="search-bar" method="post"
              action="${pageContext.request.contextPath}/admin/categories/save" style="margin-bottom:0">
            <input type="text" name="name" value="<c:out value='${formName}'/>" placeholder="分类名称" required
                   maxlength="50">
            <input type="number" name="sortOrder" value="${empty formSortOrder ? 0 : formSortOrder}" step="1"
                   style="width:100px" title="排序号（数字小在前）">
            <button type="submit" class="btn btn-primary btn-sm">新增分类</button>
        </form>
    </section>

    <div class="card table-card" style="margin-top:18px">
        <table class="table">
            <thead>
            <tr>
                <th>ID</th>
                <th>分类名称</th>
                <th class="num">排序号</th>
                <th class="num">商品数</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="c" items="${categories}">
                <tr>
                    <td>${c.id}</td>
                    <td><c:out value="${c.name}"/></td>
                    <td class="num">${c.sortOrder}</td>
                    <td class="num">${c.productCount}</td>
                    <td class="actions">
                        <a class="btn btn-outline btn-sm"
                           href="${pageContext.request.contextPath}/admin/categories/edit?id=${c.id}">编辑</a>
                        <form class="inline-form" method="post"
                              action="${pageContext.request.contextPath}/admin/categories/delete"
                              onsubmit="return confirm('确定删除该分类吗？');">
                            <input type="hidden" name="id" value="${c.id}">
                            <button type="submit" class="btn btn-danger btn-sm">删除</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty categories}">
                <tr>
                    <td colspan="5" class="muted" style="text-align:center;padding:28px">暂无分类</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
