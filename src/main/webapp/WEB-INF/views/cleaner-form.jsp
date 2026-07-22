<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${cleaner != null ? 'Edit' : 'Add'} Cleaner - Cleaning Inventory System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="fragments/header.jspf" %>

<main class="app-content">
    <h1>${cleaner != null ? 'Edit' : 'Add'} Cleaner</h1>

    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>

    <div class="card" style="max-width:520px;">
        <form method="post"
              action="${pageContext.request.contextPath}/cleaners">

            <c:if test="${cleaner != null && cleaner.cleanerId > 0}">
                <input type="hidden"
                       name="cleanerId"
                       value="${cleaner.cleanerId}">
            </c:if>

            <div class="form-group">
                <label for="fullName">Full Name</label>
                <input type="text"
                       id="fullName"
                       name="fullName"
                       value="${cleaner.fullName}"
                       maxlength="100"
                       required>
            </div>

            <div class="form-group">
                <label for="employeeNo">Employee Number</label>
                <input type="text"
                       id="employeeNo"
                       name="employeeNo"
                       value="${cleaner.employeeNo}"
                       maxlength="30"
                       required>
            </div>

            <div class="form-group">
                <label for="department">Department</label>
                <input type="text"
                       id="department"
                       name="department"
                       value="${cleaner.department}"
                       maxlength="100">
            </div>

            <div class="form-group">
                <label for="phone">Phone Number</label>
                <input type="text"
                       id="phone"
                       name="phone"
                       value="${cleaner.phone}"
                       maxlength="30">
            </div>

            <button type="submit" class="btn">Save Cleaner</button>

            <a href="${pageContext.request.contextPath}/cleaners"
               class="btn secondary">
                Cancel
            </a>
        </form>
    </div>
</main>
</body>
</html>
