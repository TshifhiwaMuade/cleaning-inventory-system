<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dashboard - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="fragments/header.jspf" %>

<main class="app-content">
    <h1>Dashboard</h1>
    <p class="page-subtitle">Stock levels and recent activity at a glance.</p>

    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>

    <div class="stat-grid">
        <div class="stat-card">
            <div class="stat-value">${totalMaterials}</div>
            <div class="stat-label">Total Materials</div>
        </div>
        <div class="stat-card low-stock">
            <div class="stat-value">${lowStockCount}</div>
            <div class="stat-label">Low Stock Items</div>
        </div>
        <div class="stat-card">
            <div class="stat-value">${totalSuppliers}</div>
            <div class="stat-label">Total Suppliers</div>
        </div>
        <div class="stat-card">
            <div class="stat-value">${totalCleaners}</div>
            <div class="stat-label">Total Cleaners</div>
        </div>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Recent Issuances</h2>

        <table class="data-table">
            <thead>
            <tr>
                <th>Date Issued</th>
                <th>Material</th>
                <th>Cleaner</th>
                <th class="num">Quantity</th>
                <th>Issued By</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="i" items="${recentIssuances}">
                <tr>
                    <td><fmt:formatDate value="${i.issuedAt}" pattern="yyyy-MM-dd HH:mm" /></td>
                    <td><c:out value="${i.materialName}" /></td>
                    <td><c:out value="${i.cleanerName}" /></td>
                    <td class="num">${i.quantityIssued}</td>
                    <td><c:out value="${i.issuedByUsername}" /></td>
                </tr>
            </c:forEach>
            <c:if test="${empty recentIssuances}">
                <tr class="empty-row">
                    <td colspan="5">No stock has been issued yet.</td>
                </tr>
            </c:if>
            </tbody>
        </table>

        <p style="margin-bottom:0;">
            <a href="${pageContext.request.contextPath}/issuances">View full issuance history</a>
            &nbsp;|&nbsp;
            <a href="${pageContext.request.contextPath}/reports">Reports</a>
        </p>
    </div>
</main>
</body>
</html>
