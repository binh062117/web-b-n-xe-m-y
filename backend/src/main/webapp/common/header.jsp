<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<header class="site-header">
    <a class="brand" href="${pageContext.request.contextPath}/home">MotoSales</a>
    <nav>
        <a href="${pageContext.request.contextPath}/products">Xe máy</a>
        <a href="${pageContext.request.contextPath}/cart">Giỏ hàng</a>
        <a href="${pageContext.request.contextPath}/order-history">Lịch sử</a>
        <c:if test="${sessionScope.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/admin/dashboard">Admin</a>
        </c:if>
        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <span>${sessionScope.currentUser.fullName}</span>
                <a href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
            </c:otherwise>
        </c:choose>
    </nav>
</header>
