<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Danh sách xe máy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <h1>Danh sách xe máy</h1>
    <form class="toolbar" method="get" action="${pageContext.request.contextPath}/products">
        <input name="keyword" value="${param.keyword}" placeholder="Tìm theo hãng, model, phân khối">
        <select name="brandId">
            <option value="">Tất cả hãng</option>
            <c:forEach var="brand" items="${brands}">
                <option value="${brand.id}" ${param.brandId == brand.id ? 'selected' : ''}>${brand.name}</option>
            </c:forEach>
        </select>
        <input name="minPrice" value="${param.minPrice}" placeholder="Giá từ">
        <input name="maxPrice" value="${param.maxPrice}" placeholder="Giá đến">
        <button type="submit">Lọc</button>
    </form>
    <div class="grid">
        <c:forEach var="motorcycle" items="${motorcycles}">
            <article class="motorcycle-card">
                <c:if test="${not empty motorcycle.displayImage}">
                    <img src="${motorcycle.displayImage}" alt="${motorcycle.modelName}">
                </c:if>
                <h3>${motorcycle.brandName} ${motorcycle.modelName}</h3>
                <p>${motorcycle.engineCapacity} · ${motorcycle.color}</p>
                <strong><fmt:formatNumber value="${motorcycle.price}" type="currency" currencySymbol="VND "/></strong>
                <a href="${pageContext.request.contextPath}/product-detail?id=${motorcycle.id}">Xem chi tiết</a>
            </article>
        </c:forEach>
    </div>
</main>
<jsp:include page="/common/footer.jsp"/>
</body>
</html>
