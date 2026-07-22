<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Issue Stock - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="fragments/header.jspf" %>

<main class="app-content">
    <h1>Issue Stock</h1>

    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>

    <div class="card" style="max-width:480px;">
        <form method="post" action="${pageContext.request.contextPath}/issuances">

            <div class="form-group">
                <label for="materialId">Material</label>
                <select id="materialId" name="materialId" required>
                    <option value="">-- Select material --</option>
                    <c:forEach var="m" items="${materials}">
                        <option value="${m.materialId}">${m.name} (${m.quantity} ${m.unit} available)</option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="cleanerId">Cleaner</label>
                <select id="cleanerId" name="cleanerId" required>
                    <option value="">-- Select cleaner --</option>
                    <c:forEach var="c" items="${cleaners}">
                        <option value="${c.cleanerId}">${c.fullName} (${c.employeeNo})</option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="quantity">Quantity to Issue</label>
                <input type="number" id="quantity" name="quantity" min="1" required>
            </div>

            <button type="submit" class="btn">Issue Stock</button>
            <a href="${pageContext.request.contextPath}/issuances" class="btn secondary">Cancel</a>
        </form>
    </div>
</main>
</body>
</html>