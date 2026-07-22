<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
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

    <%-- Report picker, always visible so you can switch reports.
         The current report is the solid button; the rest are secondary. --%>
    <div class="search-bar">
        <a href="${pageContext.request.contextPath}/reports?type=inventory"
           class="btn ${reportType == 'inventory' ? '' : 'secondary'}">Full Inventory</a>
        <a href="${pageContext.request.contextPath}/reports?type=low-stock"
           class="btn ${reportType == 'low-stock' ? '' : 'secondary'}">Low Stock</a>
        <a href="${pageContext.request.contextPath}/reports?type=issuance-history"
           class="btn ${reportType == 'issuance-history' ? '' : 'secondary'}">Issuance History</a>
        <a href="${pageContext.request.contextPath}/reports?type=material-usage"
           class="btn ${reportType == 'material-usage' ? '' : 'secondary'}">Material Usage</a>
    </div>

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
        <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>Material</th>
                <th>Unit</th>
                <th class="num">Quantity On Hand</th>
                <th class="num">Reorder Level</th>
                <th>Supplier</th>
                <th>Status</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="m" items="${materials}">
                <tr>
                    <td><c:out value="${m.name}" /></td>
                    <td><c:out value="${m.unit}" /></td>
                    <td class="num">${m.quantity}</td>
                    <td class="num">${m.reorderLevel}</td>
                    <td><c:out value="${m.supplierName}" /></td>
                    <td>
                        <c:choose>
                            <c:when test="${m.quantity <= m.reorderLevel}">
                                <span class="badge low">Reorder</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge ok">OK</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty materials}">
                <tr class="empty-row"><td colspan="6">No materials to report.</td></tr>
            </c:if>
            </tbody>
        </table>
        </div>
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
               class="btn secondary">Clear</a>
        </form>

        <div class="table-wrap">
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
            <c:forEach var="i" items="${issuances}">
                <tr>
                    <td><fmt:formatDate value="${i.issuedAt}" pattern="yyyy-MM-dd HH:mm" /></td>
                    <td><c:out value="${i.materialName}" /></td>
                    <td><c:out value="${i.cleanerName}" /></td>
                    <td class="num">${i.quantityIssued}</td>
                    <td><c:out value="${i.issuedByUsername}" /></td>
                </tr>
            </c:forEach>
            <c:if test="${empty issuances}">
                <tr class="empty-row"><td colspan="5">No issuances match these filters.</td></tr>
            </c:if>
            </tbody>
        </table>
        </div>
    </c:if>

    <%-- ---------------- material usage ---------------- --%>
    <c:if test="${reportType == 'material-usage'}">
        <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>Material</th>
                <th class="num">Total Quantity Issued</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="row" items="${usage}">
                <tr>
                    <td><c:out value="${row[0]}" /></td>
                    <td class="num">${row[1]}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty usage}">
                <tr class="empty-row"><td colspan="2">No stock has been issued yet.</td></tr>
            </c:if>
            </tbody>
        </table>
        </div>
    </c:if>
</main>

</body>
</html>
