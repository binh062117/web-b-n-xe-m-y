<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đăng nhập</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page narrow">
    <h1>Đăng nhập</h1>
    <c:if test="${not empty error}"><p class="alert">${error}</p></c:if>
    <c:if test="${not empty message}"><p class="success">${message}</p></c:if>
    <form method="post" action="${pageContext.request.contextPath}/login" data-validate>
        <input type="email" name="email" placeholder="Email" required>
        <input type="password" name="password" placeholder="Mật khẩu" required minlength="6">
        <button type="submit">Đăng nhập</button>
    </form>
    <a class="primary-button full-width" href="${pageContext.request.contextPath}/auth/google">Đăng nhập bằng Gmail</a>
    <p>Tài khoản demo: admin@motosales.local / 123456</p>
    <a href="${pageContext.request.contextPath}/register">Tạo tài khoản</a>
</main>
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>
</body>
</html>
