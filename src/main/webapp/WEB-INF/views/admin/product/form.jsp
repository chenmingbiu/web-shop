<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${empty product.id ? '新增商品' : '编辑商品'} · 管理后台 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="container">
    <h1 class="page-title">${empty product.id ? '新增商品' : '编辑商品'}</h1>
    <jsp:include page="/WEB-INF/views/admin/nav.jsp"/>

    <c:if test="${not empty error}">
        <p class="alert alert-error" style="margin-top:16px"><c:out value="${error}"/></p>
    </c:if>

    <section class="card" style="margin-top:16px;max-width:720px">
        <form class="form" method="post" action="${pageContext.request.contextPath}/admin/products/save"
              enctype="multipart/form-data">
            <c:if test="${not empty product.id}">
                <input type="hidden" name="id" value="${product.id}">
            </c:if>

            <label>商品名称
                <input type="text" name="name" value="<c:out value='${product.name}'/>" required maxlength="120">
            </label>

            <div class="form-row">
                <label>所属分类
                    <select name="categoryId" required>
                        <option value="">请选择分类</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}" ${product.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option>
                        </c:forEach>
                    </select>
                </label>
                <label>状态
                    <select name="status">
                        <option value="on_sale" ${product.status eq 'off_sale' ? '' : 'selected'}>上架（顾客可见）</option>
                        <option value="off_sale" ${product.status eq 'off_sale' ? 'selected' : ''}>下架（顾客不可见）</option>
                    </select>
                </label>
            </div>

            <div class="form-row">
                <label>价格（元）
                    <input type="number" name="price" step="0.01" min="0" value="${product.price}" required>
                </label>
                <label>库存（件）
                    <input type="number" name="stock" min="0" step="1" value="${product.stock}" required>
                </label>
            </div>

            <label>商品描述
                <textarea name="description" rows="4" maxlength="1000"><c:out value="${product.description}"/></textarea>
            </label>

            <label>商品图片（jpg / png / gif / webp，≤ 5MB）
                <input type="file" name="image" accept="image/*">
            </label>
            <c:if test="${not empty product.imageUrl}">
                <p class="muted">当前图片：</p>
                <img class="form-preview" src="${pageContext.request.contextPath}/${product.imageUrl}" alt="">
                <p class="muted">不选择新文件则保留当前图片。</p>
            </c:if>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">保存</button>
                <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/products">返回列表</a>
            </div>
        </form>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
