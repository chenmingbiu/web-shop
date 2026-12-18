<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>确认订单 · web-shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<fmt:setLocale value="zh_CN"/>

<main class="container">
    <h1 class="page-title">确认订单</h1>

    <c:if test="${not empty sessionScope.flashError}">
        <p class="alert alert-error"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/orders/create">
        <section class="card">
            <h3 class="sub-title">商品清单</h3>
            <table class="table">
                <thead>
                <tr>
                    <th>商品</th>
                    <th class="num">单价</th>
                    <th class="num">数量</th>
                    <th class="num">小计</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${items}">
                    <tr>
                        <td><c:out value="${item.productName}"/></td>
                        <td class="num">¥<fmt:formatNumber value="${item.price}" pattern="0.00"/></td>
                        <td class="num">${item.quantity}</td>
                        <td class="num">¥<fmt:formatNumber value="${item.subtotal}" pattern="0.00"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <div class="summary-bar">
                <span>商品合计：<span class="total-amount">¥<fmt:formatNumber value="${total}" pattern="0.00"/></span></span>
            </div>
        </section>

        <section class="card" style="margin-top:18px">
            <h3 class="sub-title">收货地址</h3>
            <c:choose>
                <c:when test="${not empty addresses}">
                    <div class="address-list">
                        <c:forEach var="addr" items="${addresses}" varStatus="st">
                            <label class="address-item">
                                <input type="radio" name="addressId" value="${addr.id}" ${st.first ? 'checked' : ''}>
                                <span>
                                    <strong><c:out value="${addr.receiver}"/></strong>　<c:out value="${addr.phone}"/>
                                    <c:if test="${addr.defaultAddress}"><span class="badge badge-ok">默认</span></c:if>
                                    <br>
                                    <span class="muted"><c:out value="${addr.fullAddress}"/></span>
                                </span>
                            </label>
                        </c:forEach>
                        <label class="address-item">
                            <input type="radio" name="addressId" value="new">
                            <span>使用新地址（填写下方表单）</span>
                        </label>
                    </div>
                    <h3 class="sub-title" style="margin-top:16px">新增收货地址（可选）</h3>
                </c:when>
                <c:otherwise>
                    <input type="hidden" name="addressId" value="new">
                    <p class="muted">您还没有收货地址，请填写下方信息（提交时自动保存）：</p>
                </c:otherwise>
            </c:choose>

            <div class="form">
                <div class="form-row">
                    <label>收货人
                        <input type="text" name="receiver" maxlength="50" placeholder="姓名">
                    </label>
                    <label>联系电话
                        <input type="text" name="phone" maxlength="20" placeholder="手机号 / 固话">
                    </label>
                </div>
                <div class="form-row">
                    <label>省份
                        <input type="text" name="province" maxlength="50" placeholder="如：广东省">
                    </label>
                    <label>城市
                        <input type="text" name="city" maxlength="50" placeholder="如：广州市">
                    </label>
                </div>
                <label>详细地址
                    <input type="text" name="detail" maxlength="200" placeholder="街道、门牌号等">
                </label>
                <label class="checkbox">
                    <input type="checkbox" name="makeDefault" value="1"> 设为默认地址
                </label>
            </div>
        </section>

        <div class="summary-bar">
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/cart">返回购物车</a>
            <button type="submit" class="btn btn-primary">提交订单</button>
        </div>
    </form>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
