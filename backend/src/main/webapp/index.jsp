<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MotoSales - Đặt lịch mua xe máy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <section class="hero">
        <h1>Đặt lịch mua xe máy tại showroom</h1>
        <p>Tìm mẫu xe phù hợp, xem tồn kho, gửi lịch hẹn và theo dõi trạng thái xử lý.</p>
        <a class="primary-button" href="${pageContext.request.contextPath}/products">Xem danh sách xe</a>
    </section>
    <section>
        <h2>Xe mới cập nhật</h2>
        <div class="grid">
            <c:forEach var="motorcycle" items="${featuredMotorcycles}">
                <article class="motorcycle-card">
                    <c:if test="${not empty motorcycle.displayImage}">
                        <img src="${motorcycle.displayImage}" alt="${motorcycle.modelName}">
                    </c:if>
                    <h3>${motorcycle.brandName} ${motorcycle.modelName}</h3>
                    <p><fmt:formatNumber value="${motorcycle.price}" type="currency" currencySymbol="VND "/></p>
                    <span>Còn ${motorcycle.stockQuantity} xe</span>
                    <a href="${pageContext.request.contextPath}/product-detail?id=${motorcycle.id}">Chi tiết</a>
                </article>
            </c:forEach>
        </div>
    </section>
</main>
<jsp:include page="/common/footer.jsp"/>
</body>
</html>
