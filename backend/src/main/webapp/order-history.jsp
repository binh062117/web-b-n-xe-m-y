<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Lịch sử đơn hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <h1>Lịch sử đơn hàng</h1>
    <c:choose>
        <c:when test="${empty orders}">
            <p>Bạn chưa có đơn hàng nào.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>Mã</th>
                    <th>Ngày tạo</th>
                    <th>Tổng</th>
                    <th>Đơn hàng</th>
                    <th>Thanh toán</th>
                    <th>Showroom</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="order" items="${orders}">
                    <tr>
                        <td>#${order.id}</td>
                        <td><fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                        <td><fmt:formatNumber value="${order.totalAmount}" type="currency" currencySymbol="VND "/></td>
                        <td>${order.status}</td>
                        <td>${order.paymentProvider} - ${order.paymentStatus}</td>
                        <td>${order.showroomAddress}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
<jsp:include page="/common/footer.jsp"/>
</body>
</html>
