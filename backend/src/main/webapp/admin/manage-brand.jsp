<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý hãng xe</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <h1>Quản lý hãng xe</h1>
    <form class="toolbar" method="post" action="${pageContext.request.contextPath}/admin/brands">
        <input name="id" placeholder="ID khi cập nhật">
        <input name="name" placeholder="Tên hãng" required>
        <input name="country" placeholder="Quốc gia">
        <label><input type="checkbox" name="active" checked> Đang hoạt động</label>
        <button type="submit">Lưu hãng</button>
    </form>
    <table>
        <thead><tr><th>ID</th><th>Tên</th><th>Quốc gia</th><th>Trạng thái</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="brand" items="${brands}">
            <tr>
                <td>${brand.id}</td><td>${brand.name}</td><td>${brand.country}</td><td>${brand.active ? 'Active' : 'Inactive'}</td>
                <td>
                    <form method="post" action="${pageContext.request.contextPath}/admin/brands">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${brand.id}">
                        <button type="submit">Ẩn</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>
</body>
</html>
