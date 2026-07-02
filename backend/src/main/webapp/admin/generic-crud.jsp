<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Admin CRUD</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/common/header.jsp"/>
<main class="page">
    <h1>CRUD ${entity.label}</h1>
    <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/crud">
        <select name="entity" onchange="this.form.submit()">
            <c:forEach var="entry" items="${entities}">
                <option value="${entry.key}" ${entry.key == entityKey ? 'selected' : ''}>${entry.value.label}</option>
            </c:forEach>
        </select>
    </form>

    <form class="admin-form" method="post" action="${pageContext.request.contextPath}/admin/crud">
        <input type="hidden" name="entity" value="${entityKey}">
        <input type="hidden" name="id" value="${editing.id}">
        <c:forEach var="column" items="${entity.columns}">
            <label>
                ${column}
                <input name="${column}" value="${editing[column]}" placeholder="${column}">
            </label>
        </c:forEach>
        <button type="submit">${empty editing ? 'Tạo mới' : 'Cập nhật'}</button>
    </form>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <c:forEach var="column" items="${entity.columns}">
                <th>${column}</th>
            </c:forEach>
            <th>Thao tác</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="row" items="${rows}">
            <tr>
                <td>${row.id}</td>
                <c:forEach var="column" items="${entity.columns}">
                    <td>${row[column]}</td>
                </c:forEach>
                <td class="admin-actions">
                    <a href="${pageContext.request.contextPath}/admin/crud?entity=${entityKey}&id=${row.id}">Sửa</a>
                    <form method="post" action="${pageContext.request.contextPath}/admin/crud">
                        <input type="hidden" name="entity" value="${entityKey}">
                        <input type="hidden" name="id" value="${row.id}">
                        <input type="hidden" name="action" value="delete">
                        <button type="submit" class="secondary-button">Xóa</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>
</body>
</html>
