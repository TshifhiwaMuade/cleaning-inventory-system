<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Inventory Report - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>
<%@ include file="../fragments/header.jspf" %>

<main class="app-content">
    <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap;">
        <h1><i class="fas fa-boxes"></i> ${reportTitle}</h1>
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
                    <th>Name</th>
                    <th>Supplier</th>
                    <th>Unit</th>
                    <th>Quantity</th>
                    <th>Reorder Level</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="m" items="${data}" varStatus="status">
                    <tr>
                        <td>${status.index + 1}</td>
                        <td><strong>${m.name}</strong></td>
                        <td>${m.supplierName != null ? m.supplierName : '—'}</td>
                        <td>${m.unit}</td>
                        <td>${m.quantity}</td>
                        <td>${m.reorderLevel}</td>
                        <td>
                            <c:choose>
                                <c:when test="${m.lowStock}">
                                    <span class="badge low"><i class="fas fa-exclamation-circle"></i> Low Stock</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge ok"><i class="fas fa-check-circle"></i> OK</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty data}">
                    <tr><td colspan="7" style="text-align:center;color:#888;">No materials found.</td></tr>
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