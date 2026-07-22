<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Materials - Cleaning Inventory System</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%@ include file="fragments/header.jspf" %>

<main class="app-content">
    <h1>Materials</h1>

    <c:if test="${not empty error}">
        <div class="alert error">
            <c:out value="${error}" />
        </div>
    </c:if>

    <form class="search-bar"
          method="get"
          action="${pageContext.request.contextPath}/materials">

        <input type="text"
               name="q"
               placeholder="Search materials by name..."
               value="${keyword}">

        <label style="display:flex;align-items:center;gap:6px;">
            <input type="checkbox"
                   name="lowStockOnly"
                   value="true"
                   ${lowStockOnly ? 'checked' : ''}>
            Show low stock only
        </label>

        <button type="submit" class="btn">
            Search
        </button>

        <a href="${pageContext.request.contextPath}/materials"
           class="btn secondary">
            Clear
        </a>

        <a href="${pageContext.request.contextPath}/materials?action=new"
           class="btn spacer">
            + Add Material
        </a>
    </form>

    <div class="table-wrap">
    <table class="data-table">
        <thead>
        <tr>
            <th>Name</th>
            <th>Description</th>
            <th>Supplier</th>
            <th>Unit</th>
            <th class="num">Quantity</th>
            <th class="num">Reorder Level</th>
            <th>Status</th>
            <th>Actions</th>
        </tr>
        </thead>

        <tbody>
        <c:forEach var="m" items="${materials}">
            <tr class="${m.lowStock ? 'low-stock-row' : ''}">
                <td><c:out value="${m.name}" /></td>
                <td><c:out value="${m.description}" /></td>

                <td>
                    <c:choose>
                        <c:when test="${not empty m.supplierName}">
                            <c:out value="${m.supplierName}" />
                        </c:when>
                        <c:otherwise>
                            —
                        </c:otherwise>
                    </c:choose>
                </td>

                <td><c:out value="${m.unit}" /></td>
                <td class="num"><c:out value="${m.quantity}" /></td>
                <td class="num"><c:out value="${m.reorderLevel}" /></td>

                <td>
                    <c:choose>
                        <c:when test="${m.lowStock}">
                            <span class="badge low">Low Stock</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge ok">In Stock</span>
                        </c:otherwise>
                    </c:choose>
                </td>

                <td>
                    <span class="row-actions">
                        <a href="${pageContext.request.contextPath}/materials?action=edit&id=${m.materialId}">
                            Edit
                        </a>

                        <a href="${pageContext.request.contextPath}/materials/delete?id=${m.materialId}"
                           onclick="return confirm('Delete this material?');"
                           class="link-danger">
                            Delete
                        </a>
                    </span>
                </td>
            </tr>
        </c:forEach>

        <c:if test="${empty materials}">
            <tr class="empty-row">
                <td colspan="8">No materials found.</td>
            </tr>
        </c:if>
        </tbody>
    </table>
    </div>
</main>

</body>
</html>
