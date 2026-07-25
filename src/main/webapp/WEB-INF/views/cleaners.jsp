<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Cleaners - Cleaning Inventory System</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%@ include file="fragments/header.jspf" %>

<main class="app-content">
    <h1>Cleaners</h1>

    <c:if test="${not empty error}">
        <div class="alert error">
            <c:out value="${error}" />
        </div>
    </c:if>

    <form class="search-bar"
          method="get"
          action="${pageContext.request.contextPath}/cleaners">

        <input type="text"
               name="q"
               placeholder="Search by name or employee no..."
               value="${keyword}">

        <button type="submit" class="btn">Search</button>

        <a href="${pageContext.request.contextPath}/cleaners?action=new"
           class="btn">
            + Add Cleaner
        </a>
    </form>

    <table class="data-table">
        <thead>
        <tr>
            <th>Full Name</th>
            <th>Employee No</th>
            <th>Department</th>
            <th>Phone</th>
            <th>Actions</th>
        </tr>
        </thead>

        <tbody>
        <c:forEach var="cleaner" items="${cleaners}">
            <tr>
                <td><c:out value="${cleaner.fullName}" /></td>
                <td><c:out value="${cleaner.employeeNo}" /></td>
                <td><c:out value="${cleaner.department}" /></td>
                <td><c:out value="${cleaner.phone}" /></td>
                <td>
                    <a href="${pageContext.request.contextPath}/cleaners?action=edit&id=${cleaner.cleanerId}">
                        Edit
                    </a>

                    &nbsp;|&nbsp;

                    <a href="${pageContext.request.contextPath}/cleaners/delete?id=${cleaner.cleanerId}"
                       onclick="return confirm('Delete this cleaner?');"
                       style="color:#a4262c;">
                        Delete
                    </a>
                </td>
            </tr>
        </c:forEach>

        <c:if test="${empty cleaners}">
            <tr>
                <td colspan="5"
                    style="text-align:center;color:#888;">
                    No cleaners found.
                </td>
            </tr>
        </c:if>
        </tbody>
    </table>
</main>

</body>
</html>
