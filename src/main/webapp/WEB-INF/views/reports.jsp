<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${not empty reportTitle ? reportTitle : 'Reports'} - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%@ include file="fragments/header.jspf" %>

<main class="app-content">
    <h1>${not empty reportTitle ? reportTitle : 'Reports'}</h1>

    <c:if test="${not empty error}">
        <div class="alert error"><c:out value="${error}" /></div>
    </c:if>

    <%-- Report picker, always visible so you can switch reports --%>
    <form class="search-bar" method="get"
          action="${pageContext.request.contextPath}/reports">
        <a href="${pageContext.request.contextPath}/reports?type=inventory"
           class="btn">Full Inventory</a>
        <a href="${pageContext.request.contextPath}/reports?type=low-stock"
           class="btn">Low Stock</a>
        <a href="${pageContext.request.contextPath}/reports?type=issuance-history"
           class="btn">Issuance History</a>
        <a href="${pageContext.request.contextPath}/reports?type=material-usage"
           class="btn">Material Usage</a>
    </form>

    <%-- ---------------- index ---------------- --%>
    <c:if test="${reportType == 'index'}">
        <div class="card">
            <p>Select a report above.</p>
            <ul>
                <li><strong>Full Inventory</strong> — every material with current stock on hand.</li>
                <li><strong>Low Stock</strong> — materials at or below their reorder level.</li>
                <li><strong>Issuance History</strong> — every stock-out event, filterable.</li>
                <li><strong>Material Usage</strong> — total quantity issued per material.</li>
            </ul>
        </div>
    </c:if>

    <%-- ------- inventory / low-stock (same columns) ------- --%>
    <c:if test="${reportType == 'inventory' or reportType == 'low-stock'}">
        <table class="data-table">
            <thead>
            <tr>
                <th>Material</th>
                <th>Unit</th>
                <th>Quantity On Hand</th>
                <th>Reorder Level</th>
                <th>Supplier</th>
                <th>Status</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="m" items="${materials}">
                <tr>
                    <td><c:out value="${m.name}" /></td>
                    <td><c:out value="${m.unit}" /></td>
                    <td>${m.quantity}</td>
                    <td>${m.reorderLevel}</td>
                    <td><c:out value="${m.supplierName}" /></td>
                    <td>
                        <c:choose>
                            <c:when test="${m.quantity <= m.reorderLevel}">
                                <span style="color:#a4262c;font-weight:600;">Reorder</span>
                            </c:when>
                            <c:otherwise>
                                <span style="color:#107c10;">OK</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty materials}">
                <tr><td colspan="6" style="text-align:center;color:#888;">
                    No materials to report.
                </td></tr>
            </c:if>
            </tbody>
        </table>
    </c:if>

    <%-- ---------------- issuance history ---------------- --%>
    <c:if test="${reportType == 'issuance-history'}">
        <form class="search-bar" method="get"
              action="${pageContext.request.contextPath}/reports">
            <input type="hidden" name="type" value="issuance-history">

            <select name="cleanerId">
                <option value="">All cleaners</option>
                <c:forEach var="c" items="${cleaners}">
                    <option value="${c.cleanerId}"
                            ${selectedCleanerId == c.cleanerId ? 'selected' : ''}>
                        <c:out value="${c.fullName}" />
                    </option>
                </c:forEach>
            </select>

            <select name="materialId">
                <option value="">All materials</option>
                <c:forEach var="m" items="${materials}">
                    <option value="${m.materialId}"
                            ${selectedMaterialId == m.materialId ? 'selected' : ''}>
                        <c:out value="${m.name}" />
                    </option>
                </c:forEach>
            </select>

            <input type="date" name="fromDate" value="${fromDate}" title="From date">
            <input type="date" name="toDate"   value="${toDate}"   title="To date">

            <button type="submit" class="btn">Filter</button>
            <a href="${pageContext.request.contextPath}/reports?type=issuance-history"
               class="btn" style="background:#888;">Clear</a>
        </form>

        <table class="data-table">
            <thead>
            <tr>
                <th>Date Issued</th>
                <th>Material</th>
                <th>Cleaner</th>
                <th>Quantity</th>
                <th>Issued By</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="i" items="${issuances}">
                <tr>
                    <td><fmt:formatDate value="${i.issuedAt}" pattern="yyyy-MM-dd HH:mm" /></td>
                    <td><c:out value="${i.materialName}" /></td>
                    <td><c:out value="${i.cleanerName}" /></td>
                    <td>${i.quantityIssued}</td>
                    <td><c:out value="${i.issuedByUsername}" /></td>
                </tr>
            </c:forEach>
            <c:if test="${empty issuances}">
                <tr><td colspan="5" style="text-align:center;color:#888;">
                    No issuances match these filters.
                </td></tr>
            </c:if>
            </tbody>
        </table>
    </c:if>

    <%-- ---------------- material usage ---------------- --%>
    <c:if test="${reportType == 'material-usage'}">
        <table class="data-table">
            <thead>
            <tr>
                <th>Material</th>
                <th>Total Quantity Issued</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="row" items="${usage}">
                <tr>
                    <td><c:out value="${row[0]}" /></td>
                    <td>${row[1]}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty usage}">
                <tr><td colspan="2" style="text-align:center;color:#888;">
                    No stock has been issued yet.
                </td></tr>
            </c:if>
            </tbody>
        </table>
    </c:if>
</main>

</body>
</html>
