<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đăng ký</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page narrow">
    <h1>Đăng ký tài khoản</h1>
    <c:if test="${not empty error}"><p class="alert">${error}</p></c:if>
    <form method="post" action="${pageContext.request.contextPath}/register" data-validate>
        <input name="fullName" placeholder="Họ tên" required>
        <input type="email" name="email" placeholder="Email" required>
        <input type="password" name="password" placeholder="Mật khẩu" required minlength="6">
        <input type="password" name="confirmPassword" placeholder="Nhập lại mật khẩu" required minlength="6">
        <button type="submit">Đăng ký</button>
    </form>
</main>
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>
</body>
</html>
