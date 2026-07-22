<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Stock Issuance - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="fragments/header.jspf" %>

<main class="app-content">
    <h1>Stock Issuance</h1>

    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>
    <c:if test="${not empty success}">
        <div class="alert success">${success}</div>
    </c:if>

    <div class="search-bar">
        <a href="${pageContext.request.contextPath}/issuances?action=new" class="btn">+ Issue Stock</a>
    </div>

    <table class="data-table">
        <thead>
        <tr>
            <th>Date</th>
            <th>Material</th>
            <th>Quantity</th>
            <th>Cleaner</th>
            <th>Issued By</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="i" items="${issuances}">
            <tr>
                <td><fmt:formatDate value="${i.issuedAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td>${i.materialName}</td>
                <td>${i.quantityIssued}</td>
                <td>${i.cleanerName}</td>
                <td>${i.issuedByUsername != null ? i.issuedByUsername : '—'}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty issuances}">
            <tr><td colspan="5" style="text-align:center;color:#888;">No issuance history yet.</td></tr>
        </c:if>
        </tbody>
    </table>
</main>
</body>
</html>