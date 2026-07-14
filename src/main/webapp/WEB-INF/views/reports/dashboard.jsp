<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Reports - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>
<%@ include file="../fragments/header.jspf" %>

<main class="app-content">
    <h1><i class="fas fa-chart-bar"></i> Reports</h1>
    
    <p style="color:#666; margin-bottom: 20px;">
        Generated at: <strong>${generatedAt}</strong>
    </p>

    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>

    <!-- Report Cards -->
    <div class="report-grid" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 20px;">
        
        <div class="report-card card" style="cursor: pointer; border-left: 5px solid #2e5496;"
             onclick="window.location.href='${pageContext.request.contextPath}/reports?type=inventory'">
            <div style="display: flex; justify-content: space-between; align-items: center;">
                <div>
                    <h3 style="margin:0; color:#1f3864;">Inventory Report</h3>
                    <p style="color:#666; margin:5px 0 0;">${totalMaterials} materials</p>
                </div>
                <i class="fas fa-boxes" style="font-size: 2rem; color: #2e5496;"></i>
            </div>
            <p style="margin-top:10px; color:#888; font-size:0.9rem;">
                View all materials with current stock levels
            </p>
        </div>

        <div class="report-card card" style="cursor: pointer; border-left: 5px solid #c55a11;"
             onclick="window.location.href='${pageContext.request.contextPath}/reports?type=low-stock'">
            <div style="display: flex; justify-content: space-between; align-items: center;">
                <div>
                    <h3 style="margin:0; color:#1f3864;">Low Stock Report</h3>
                    <p style="color:#666; margin:5px 0 0;">Items below reorder level</p>
                </div>
                <i class="fas fa-exclamation-triangle" style="font-size: 2rem; color: #c55a11;"></i>
            </div>
            <p style="margin-top:10px; color:#888; font-size:0.9rem;">
                Identify materials that need reordering
            </p>
        </div>

        <div class="report-card card" style="cursor: pointer; border-left: 5px solid #375623;"
             onclick="window.location.href='${pageContext.request.contextPath}/reports?type=issuance-history'">
            <div style="display: flex; justify-content: space-between; align-items: center;">
                <div>
                    <h3 style="margin:0; color:#1f3864;">Issuance History</h3>
                    <p style="color:#666; margin:5px 0 0;">${totalIssuances} issuances</p>
                </div>
                <i class="fas fa-history" style="font-size: 2rem; color: #375623;"></i>
            </div>
            <p style="margin-top:10px; color:#888; font-size:0.9rem;">
                Complete transaction history
            </p>
        </div>

        <div class="report-card card" style="cursor: pointer; border-left: 5px solid #7d4e9e;"
             onclick="window.location.href='${pageContext.request.contextPath}/reports?type=material-usage'">
            <div style="display: flex; justify-content: space-between; align-items: center;">
                <div>
                    <h3 style="margin:0; color:#1f3864;">Material Usage</h3>
                    <p style="color:#666; margin:5px 0 0;">Usage summary</p>
                </div>
                <i class="fas fa-chart-pie" style="font-size: 2rem; color: #7d4e9e;"></i>
            </div>
            <p style="margin-top:10px; color:#888; font-size:0.9rem;">
                See which materials are used most
            </p>
        </div>
    </div>
</main>
</body>
</html>