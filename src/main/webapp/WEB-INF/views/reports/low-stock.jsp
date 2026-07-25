<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Low Stock Report - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>
<%@ include file="../fragments/header.jspf" %>

<main class="app-content">
    <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap;">
        <h1><i class="fas fa-exclamation-triangle" style="color:#c55a11;"></i> ${reportTitle}</h1>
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

    <c:choose>
        <c:when test="${empty data}">
            <div class="alert success">
                <i class="fas fa-check-circle"></i> All materials are well-stocked. No low stock items found!
            </div>
        </c:when>
        <c:otherwise>
            <div class="alert error">
                <i class="fas fa-exclamation-triangle"></i> 
                <strong>${data.size()} items</strong> are below their reorder level and need attention.
            </div>
            
            <div class="card" style="overflow-x: auto;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Name</th>
                            <th>Supplier</th>
                            <th>Unit</th>
                            <th>Current Stock</th>
                            <th>Reorder Level</th>
                            <th>Shortage</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="m" items="${data}" varStatus="status">
                            <tr style="background: #fbeaea;">
                                <td>${status.index + 1}</td>
                                <td><strong>${m.name}</strong></td>
                                <td>${m.supplierName != null ? m.supplierName : '—'}</td>
                                <td>${m.unit}</td>
                                <td><strong style="color:#a4262c;">${m.quantity}</strong></td>
                                <td>${m.reorderLevel}</td>
                                <td><strong style="color:#a4262c;">${m.reorderLevel - m.quantity}</strong></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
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