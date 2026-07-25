<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Material Usage Report - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>
<%@ include file="../fragments/header.jspf" %>

<main class="app-content">
    <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap;">
        <h1><i class="fas fa-chart-pie" style="color:#7d4e9e;"></i> ${reportTitle}</h1>
        <div>
            <button onclick="window.print()" class="btn" style="background:#888;">
                <i class="fas fa-print"></i> Print
            </button>
            <a href="${pageContext.request.contextPath}/reports" class="btn" style="background:#888;">
                <i class="fas fa-arrow-left"></i> Back
            </a>
        </div>
    </div>
    
    <p style="color:#666; margin-bottom: 20px;">
        Generated at: <strong>${generatedAt}</strong>
    </p>

    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>

    <div class="card" style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>#</th>
                    <th>Material</th>
                    <th>Unit</th>
                    <th>Total Issued</th>
                    <th>Times Issued</th>
                    <th>Current Stock</th>
                    <th>Usage Trend</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="row" items="${data}" varStatus="status">
                    <c:set var="totalIssued" value="${row[2]}"/>
                    <tr>
                        <td>${status.index + 1}</td>
                        <td><strong>${row[0]}</strong></td>
                        <td>${row[1]}</td>
                        <td><strong style="color:#2e5496;">${totalIssued}</strong></td>
                        <td>${row[3]}</td>
                        <td>${row[4]}</td>
                        <td>
                            <c:choose>
                                <c:when test="${totalIssued >= 50}">
                                    <span class="badge" style="background:#2e5496; color:white;">High Usage</span>
                                </c:when>
                                <c:when test="${totalIssued >= 20}">
                                    <span class="badge" style="background:#c55a11; color:white;">Medium Usage</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge ok">Low Usage</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty data}">
                    <tr><td colspan="7" style="text-align:center;color:#888;">No usage data available.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</main>

<style>
    @media print {
        header.app-header, nav.app-nav, .btn { display: none; }
        .app-content { margin: 0; padding: 20px; }
        .card { border: none; }
        table.data-table th { background: #1f3864 !important; color: white !important; }
    }
</style>
</body>
</html>