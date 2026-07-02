<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Giỏ hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <h1>Giỏ hàng</h1>
    <c:choose>
        <c:when test="${empty cartItems}">
            <p>Giỏ hàng đang trống.</p>
            <a class="primary-button" href="${pageContext.request.contextPath}/products">Xem xe máy</a>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>Xe</th>
                    <th>Số lượng</th>
                    <th>Đơn giá</th>
                    <th>Thành tiền</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${cartItems}">
                    <tr>
                        <td>${item.motorcycle.brandName} ${item.motorcycle.modelName}</td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/cart" class="inline-form">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="motorcycleId" value="${item.motorcycle.id}">
                                <input type="number" name="quantity" min="1" value="${item.quantity}" required>
                                <button type="submit">Cập nhật</button>
                            </form>
                        </td>
                        <td><fmt:formatNumber value="${item.motorcycle.price}" type="currency" currencySymbol="VND "/></td>
                        <td><fmt:formatNumber value="${item.lineTotal}" type="currency" currencySymbol="VND "/></td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/cart">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="motorcycleId" value="${item.motorcycle.id}">
                                <button type="submit" class="secondary-button">Xóa</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <h2>Tổng: <fmt:formatNumber value="${cartTotal}" type="currency" currencySymbol="VND "/></h2>
            <a class="primary-button" href="${pageContext.request.contextPath}/checkout">Đặt mua</a>
        </c:otherwise>
    </c:choose>
</main>
<jsp:include page="/common/footer.jsp"/>
</body>
</html>
