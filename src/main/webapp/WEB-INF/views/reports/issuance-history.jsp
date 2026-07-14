<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Issuance History Report - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>
<%@ include file="../fragments/header.jspf" %>

<main class="app-content">
    <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap;">
        <h1><i class="fas fa-history"></i> ${reportTitle}</h1>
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
                    <th>Date</th>
                    <th>Material</th>
                    <th>Quantity</th>
                    <th>Cleaner</th>
                    <th>Issued By</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="i" items="${data}" varStatus="status">
                    <tr>
                        <td>${status.index + 1}</td>
                        <td><fmt:formatDate value="${i.issuedAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                        <td><strong>${i.materialName}</strong></td>
                        <td>${i.quantityIssued}</td>
                        <td>${i.cleanerName}</td>
                        <td>${i.issuedByUsername != null ? i.issuedByUsername : '—'}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty data}">
                    <tr><td colspan="6" style="text-align:center;color:#888;">No issuance records found.</td></tr>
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