<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý xe máy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <h1>Quản lý xe máy</h1>
    <form class="admin-form" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/admin/products">
        <input name="id" placeholder="ID khi cập nhật">
        <select name="brandId" required>
            <option value="">Chọn hãng</option>
            <c:forEach var="brand" items="${brands}">
                <option value="${brand.id}">${brand.name}</option>
            </c:forEach>
        </select>
        <input name="modelName" placeholder="Model" required>
        <input name="engineCapacity" placeholder="Phân khối">
        <input name="color" placeholder="Màu sắc">
        <input name="price" type="number" min="0" step="1000" placeholder="Giá" required>
        <input name="stockQuantity" type="number" min="0" placeholder="Tồn kho" required>
        <input name="imageUrl" placeholder="Image URL hoặc upload file bên dưới">
        <input type="file" name="imageFile" accept="image/*">
        <textarea name="description" placeholder="Mô tả"></textarea>
        <label><input type="checkbox" name="active" checked> Đang bán</label>
        <button type="submit">Lưu xe</button>
    </form>
    <table>
        <thead><tr><th>ID</th><th>Ảnh</th><th>Xe</th><th>Giá</th><th>Tồn</th><th>Trạng thái</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="m" items="${motorcycles}">
            <tr>
                <td>${m.id}</td>
                <td><c:if test="${not empty m.displayImage}"><img class="thumb" src="${m.displayImage}" alt="${m.modelName}"></c:if></td>
                <td>${m.brandName} ${m.modelName}</td>
                <td><fmt:formatNumber value="${m.price}" type="currency" currencySymbol="VND "/></td>
                <td>${m.stockQuantity}</td>
                <td>${m.active ? 'Active' : 'Inactive'}</td>
                <td>
                    <form method="post" action="${pageContext.request.contextPath}/admin/products">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${m.id}">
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
