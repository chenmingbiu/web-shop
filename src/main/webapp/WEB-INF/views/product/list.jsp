<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>全部商品 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container">
    <h1 class="page-title">全部商品</h1>

    <!-- 分类筛选 -->
    <div class="category-tabs">
        <c:url var="allUrl" value="/products">
            <c:param name="keyword" value="${query.keyword}"/>
            <c:param name="sort" value="${query.sort}"/>
        </c:url>
        <a href="${allUrl}" class="${empty query.categoryId ? 'active' : ''}">全部</a>
        <c:forEach var="cat" items="${categories}">
            <c:url var="catUrl" value="/products">
                <c:param name="categoryId" value="${cat.id}"/>
                <c:param name="keyword" value="${query.keyword}"/>
                <c:param name="sort" value="${query.sort}"/>
            </c:url>
            <a href="${catUrl}" class="${query.categoryId == cat.id ? 'active' : ''}"><c:out value="${cat.name}"/></a>
        </c:forEach>
    </div>

    <!-- 搜索 / 排序 -->
    <form class="search-bar" method="get" action="${pageContext.request.contextPath}/products">
        <input type="text" name="keyword" value="<c:out value='${query.keyword}'/>" placeholder="搜索商品名称或描述">
        <c:if test="${not empty query.categoryId}">
            <input type="hidden" name="categoryId" value="${query.categoryId}">
        </c:if>
        <select name="sort">
            <option value="default" ${query.sort eq 'default' ? 'selected' : ''}>综合排序</option>
            <option value="newest" ${query.sort eq 'newest' ? 'selected' : ''}>最新上架</option>
            <option value="price_asc" ${query.sort eq 'price_asc' ? 'selected' : ''}>价格从低到高</option>
            <option value="price_desc" ${query.sort eq 'price_desc' ? 'selected' : ''}>价格从高到低</option>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">搜索</button>
        <c:if test="${not empty query.keyword or not empty query.categoryId}">
            <a href="${pageContext.request.contextPath}/products" class="muted">清空条件</a>
        </c:if>
        <span class="muted result-count">共 ${pageResult.total} 件商品</span>
    </form>

    <c:choose>
        <c:when test="${empty pageResult.items}">
            <div class="card empty-state">
                <p>没有找到符合条件的商品。</p>
                <p class="muted">试试更换关键词或选择其他分类。</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="product-grid">
                <c:forEach var="p" items="${pageResult.items}">
                    <article class="product-card">
                        <a href="${pageContext.request.contextPath}/products/detail?id=${p.id}">
                            <c:choose>
                                <c:when test="${not empty p.imageUrl}">
                                    <img class="thumb" src="${pageContext.request.contextPath}/${p.imageUrl}"
                                         alt="<c:out value='${p.name}'/>">
                                </c:when>
                                <c:otherwise>
                                    <div class="thumb thumb-empty">暂无图片</div>
                                </c:otherwise>
                            </c:choose>
                        </a>
                        <div class="body">
                            <span class="cat"><c:out value="${p.categoryName}"/></span>
                            <a class="name"
                               href="${pageContext.request.contextPath}/products/detail?id=${p.id}"><c:out value="${p.name}"/></a>
                            <div class="price-row">
                                <span class="price">¥<fmt:formatNumber value="${p.price}" pattern="0.00"/></span>
                                <c:choose>
                                    <c:when test="${p.stock > 0}"><span class="badge badge-ok">有货</span></c:when>
                                    <c:otherwise><span class="badge badge-off">售罄</span></c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </article>
                </c:forEach>
            </div>

            <!-- 分页 -->
            <c:if test="${pageResult.totalPages > 1}">
                <nav class="pagination">
                    <c:url var="prevUrl" value="/products">
                        <c:param name="keyword" value="${query.keyword}"/>
                        <c:param name="categoryId" value="${query.categoryId}"/>
                        <c:param name="sort" value="${query.sort}"/>
                        <c:param name="page" value="${pageResult.page - 1}"/>
                    </c:url>
                    <c:choose>
                        <c:when test="${pageResult.hasPrev}"><a href="${prevUrl}">上一页</a></c:when>
                        <c:otherwise><span class="disabled">上一页</span></c:otherwise>
                    </c:choose>

                    <c:forEach var="i"
                               begin="${pageResult.page > 3 ? pageResult.page - 2 : 1}"
                               end="${pageResult.page + 2 < pageResult.totalPages ? pageResult.page + 2 : pageResult.totalPages}">
                        <c:choose>
                            <c:when test="${i == pageResult.page}"><span class="current">${i}</span></c:when>
                            <c:otherwise>
                                <c:url var="pageUrl" value="/products">
                                    <c:param name="keyword" value="${query.keyword}"/>
                                    <c:param name="categoryId" value="${query.categoryId}"/>
                                    <c:param name="sort" value="${query.sort}"/>
                                    <c:param name="page" value="${i}"/>
                                </c:url>
                                <a href="${pageUrl}">${i}</a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>

                    <c:url var="nextUrl" value="/products">
                        <c:param name="keyword" value="${query.keyword}"/>
                        <c:param name="categoryId" value="${query.categoryId}"/>
                        <c:param name="sort" value="${query.sort}"/>
                        <c:param name="page" value="${pageResult.page + 1}"/>
                    </c:url>
                    <c:choose>
                        <c:when test="${pageResult.hasNext}"><a href="${nextUrl}">下一页</a></c:when>
                        <c:otherwise><span class="disabled">下一页</span></c:otherwise>
                    </c:choose>
                </nav>
            </c:if>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
