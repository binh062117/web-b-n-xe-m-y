<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đặt mua</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page narrow">
    <h1>Đặt lịch nhận xe</h1>
    <c:if test="${not empty error}"><p class="alert">${error}</p></c:if>
    <c:if test="${empty cartItems}">
        <p>Giỏ hàng đang trống.</p>
        <a class="primary-button" href="${pageContext.request.contextPath}/products">Chọn xe</a>
    </c:if>
    <c:if test="${not empty cartItems}">
        <p>Tổng thanh toán: <strong><fmt:formatNumber value="${cartTotal}" type="currency" currencySymbol="VND "/></strong></p>
        <form method="post" action="${pageContext.request.contextPath}/checkout" data-validate>
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <label>Showroom</label>
            <select name="showroomId" required>
                <option value="">Chọn showroom</option>
                <c:forEach var="showroom" items="${showrooms}">
                    <option value="${showroom.id}">${showroom.name} - ${showroom.address}</option>
                </c:forEach>
            </select>
            <label>Ngày giờ nhận xe</label>
            <input type="datetime-local" name="appointmentDate" required>
            <label>Thanh toán</label>
            <select name="paymentProvider" required>
                <option value="VNPAY">VNPay</option>
                <option value="COD">Thanh toán tại showroom</option>
            </select>
            <textarea name="note" placeholder="Ghi chú cho showroom"></textarea>
            <button type="submit">Xác nhận đặt mua</button>
        </form>
    </c:if>
</main>
<jsp:include page="/common/footer.jsp"/>
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>
</body>
</html>
