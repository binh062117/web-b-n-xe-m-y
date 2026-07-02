<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <h1>Quản trị MotoSales</h1>
    <div class="admin-actions">
        <a class="primary-button" href="${pageContext.request.contextPath}/admin/products">Quản lý xe máy</a>
        <a class="primary-button" href="${pageContext.request.contextPath}/admin/brands">Quản lý hãng xe</a>
        <a class="primary-button" href="${pageContext.request.contextPath}/admin/crud?entity=users">CRUD A</a>
        <a class="primary-button" href="${pageContext.request.contextPath}/admin/crud?entity=orders">CRUD B</a>
        <a class="primary-button" href="${pageContext.request.contextPath}/admin/crud?entity=payments">CRUD C</a>
    </div>
    <canvas id="adminChart" width="640" height="220"></canvas>
</main>
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
new Chart(document.getElementById('adminChart'), {
  type: 'bar',
  data: {labels: ['Xe', 'Hãng', 'Đơn', 'Người dùng'], datasets: [{label: 'Demo report', data: [5, 4, 2, 2], backgroundColor: '#0b5cad'}]}
});
</script>
</body>
</html>
