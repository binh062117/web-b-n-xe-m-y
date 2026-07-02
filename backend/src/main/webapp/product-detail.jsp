<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chi tiết xe</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <c:choose>
        <c:when test="${empty motorcycle}">
            <h1>Không tìm thấy xe</h1>
        </c:when>
        <c:otherwise>
            <section class="detail">
                <c:if test="${not empty motorcycle.displayImage}">
                    <img src="${motorcycle.displayImage}" alt="${motorcycle.modelName}">
                </c:if>
                <div>
                    <h1>${motorcycle.brandName} ${motorcycle.modelName}</h1>
                    <p>${motorcycle.engineCapacity} · ${motorcycle.color}</p>
                    <h2><fmt:formatNumber value="${motorcycle.price}" type="currency" currencySymbol="VND "/></h2>
                    <p>Còn ${motorcycle.stockQuantity} xe</p>
                    <p>${motorcycle.description}</p>
                    <form method="post" action="${pageContext.request.contextPath}/cart">
                        <input type="hidden" name="motorcycleId" value="${motorcycle.id}">
                        <input type="number" name="quantity" min="1" max="${motorcycle.stockQuantity}" value="1" required>
                        <button type="submit">Thêm vào giỏ</button>
                    </form>
                </div>
            </section>
        </c:otherwise>
    </c:choose>
</main>
<jsp:include page="/common/footer.jsp"/>
</body>
</html>
