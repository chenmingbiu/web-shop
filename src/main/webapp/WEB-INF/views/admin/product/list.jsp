<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>商品管理 · 管理后台 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container">
    <h1 class="page-title">商品管理</h1>
    <jsp:include page="/WEB-INF/views/admin/nav.jsp"/>

    <c:if test="${not empty sessionScope.flash}">
        <p class="alert alert-success" style="margin-top:16px"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p class="alert alert-error" style="margin-top:16px"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <form class="search-bar" method="get" action="${pageContext.request.contextPath}/admin/products" style="margin-top:16px">
        <input type="text" name="keyword" value="<c:out value='${query.keyword}'/>" placeholder="商品名称 / 描述">
        <select name="categoryId">
            <option value="">全部分类</option>
            <c:forEach var="cat" items="${categories}">
                <option value="${cat.id}" ${query.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option>
            </c:forEach>
        </select>
        <select name="status">
            <option value="">全部状态</option>
            <option value="on_sale" ${query.status eq 'on_sale' ? 'selected' : ''}>已上架</option>
            <option value="off_sale" ${query.status eq 'off_sale' ? 'selected' : ''}>已下架</option>
        </select>
        <select name="sort">
            <option value="default" ${query.sort eq 'default' ? 'selected' : ''}>默认排序</option>
            <option value="newest" ${query.sort eq 'newest' ? 'selected' : ''}>最新创建</option>
            <option value="price_asc" ${query.sort eq 'price_asc' ? 'selected' : ''}>价格从低到高</option>
            <option value="price_desc" ${query.sort eq 'price_desc' ? 'selected' : ''}>价格从高到低</option>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">筛选</button>
        <a href="${pageContext.request.contextPath}/admin/products" class="muted">重置</a>
        <a href="${pageContext.request.contextPath}/admin/products/edit" class="btn btn-primary btn-sm" style="margin-left:auto">+ 新增商品</a>
    </form>

    <div class="card table-card">
        <table class="table">
            <thead>
            <tr>
                <th>ID</th>
                <th>图片</th>
                <th>商品名称</th>
                <th>分类</th>
                <th class="num">价格</th>
                <th class="num">库存</th>
                <th>状态</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="p" items="${pageResult.items}">
                <tr>
                    <td>${p.id}</td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty p.imageUrl}">
                                <img class="thumb-sm" src="${pageContext.request.contextPath}/${p.imageUrl}" alt="">
                            </c:when>
                            <c:otherwise><span class="muted">—</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td><c:out value="${p.name}"/></td>
                    <td><c:out value="${p.categoryName}"/></td>
                    <td class="num">¥<fmt:formatNumber value="${p.price}" pattern="0.00"/></td>
                    <td class="num">${p.stock}</td>
                    <td>
                        <c:choose>
                            <c:when test="${p.onSale}"><span class="badge badge-ok">已上架</span></c:when>
                            <c:otherwise><span class="badge badge-off">已下架</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="actions">
                        <a class="btn btn-outline btn-sm"
                           href="${pageContext.request.contextPath}/admin/products/edit?id=${p.id}">编辑</a>
                        <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/products/status">
                            <input type="hidden" name="id" value="${p.id}">
                            <c:choose>
                                <c:when test="${p.onSale}">
                                    <input type="hidden" name="status" value="off_sale">
                                    <button type="submit" class="btn btn-outline btn-sm">下架</button>
                                </c:when>
                                <c:otherwise>
                                    <input type="hidden" name="status" value="on_sale">
                                    <button type="submit" class="btn btn-outline btn-sm">上架</button>
                                </c:otherwise>
                            </c:choose>
                        </form>
                        <form class="inline-form" method="post" action="${pageContext.request.contextPath}/admin/products/delete"
                              onsubmit="return confirm('确定删除该商品吗？该操作不可恢复。');">
                            <input type="hidden" name="id" value="${p.id}">
                            <button type="submit" class="btn btn-danger btn-sm">删除</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty pageResult.items}">
                <tr>
                    <td colspan="8" class="muted" style="text-align:center;padding:28px">没有符合条件的商品</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>

    <c:if test="${pageResult.totalPages > 1}">
        <nav class="pagination">
            <c:url var="prevUrl" value="/admin/products">
                <c:param name="keyword" value="${query.keyword}"/>
                <c:param name="categoryId" value="${query.categoryId}"/>
                <c:param name="status" value="${query.status}"/>
                <c:param name="sort" value="${query.sort}"/>
                <c:param name="page" value="${pageResult.page - 1}"/>
            </c:url>
            <c:url var="nextUrl" value="/admin/products">
                <c:param name="keyword" value="${query.keyword}"/>
                <c:param name="categoryId" value="${query.categoryId}"/>
                <c:param name="status" value="${query.status}"/>
                <c:param name="sort" value="${query.sort}"/>
                <c:param name="page" value="${pageResult.page + 1}"/>
            </c:url>
            <c:if test="${pageResult.hasPrev}"><a href="${prevUrl}">上一页</a></c:if>
            <span class="current">第 ${pageResult.page} / ${pageResult.totalPages} 页（共 ${pageResult.total} 条）</span>
            <c:if test="${pageResult.hasNext}"><a href="${nextUrl}">下一页</a></c:if>
        </nav>
    </c:if>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
