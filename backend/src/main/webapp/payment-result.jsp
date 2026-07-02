<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Kết quả thanh toán</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <h1>Kết quả đơn hàng</h1>
    <c:if test="${not empty error}"><p class="alert">${error}</p></c:if>
    <c:choose>
        <c:when test="${empty order}">
            <p>Không tìm thấy đơn hàng.</p>
        </c:when>
        <c:otherwise>
            <p>Mã đơn: <strong>#${order.id}</strong></p>
            <p>Tổng tiền: <strong><fmt:formatNumber value="${order.totalAmount}" type="currency" currencySymbol="VND "/></strong></p>
            <p>Trạng thái đơn: <strong>${order.status}</strong></p>
            <p>Trạng thái thanh toán: <strong>${order.paymentProvider} - ${order.paymentStatus}</strong></p>
            <p>Hóa đơn sẽ được gửi qua email khi thanh toán thành công hoặc khi đơn COD được xác nhận.</p>
            <a class="primary-button" href="${pageContext.request.contextPath}/order-history">Xem lịch sử</a>
        </c:otherwise>
    </c:choose>
</main>
<jsp:include page="/common/footer.jsp"/>
</body>
</html>
