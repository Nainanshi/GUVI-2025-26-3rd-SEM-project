<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.time.format.DateTimeFormatter, com.financeapp.model.MonthlyNeed" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    com.financeapp.model.User user = (com.financeapp.model.User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    List<MonthlyNeed> needs = (List<MonthlyNeed>) request.getAttribute("needs");
    java.time.LocalDate month = (java.time.LocalDate) request.getAttribute("month");
    java.math.BigDecimal totalRequired = (java.math.BigDecimal) request.getAttribute("totalRequired");
    java.math.BigDecimal totalPurchased = (java.math.BigDecimal) request.getAttribute("totalPurchased");
    java.math.BigDecimal remaining = (java.math.BigDecimal) request.getAttribute("remaining");
    DateTimeFormatter mf = DateTimeFormatter.ofPattern("yyyy-MM");
%>
<html>
<head><title>Monthly Needs - Pocket Manager</title></head>
<body>
<h2>Monthly Needs for <%= month.format(mf) %> — <%= user.getUsername() %></h2>

<c:if test="${not empty error}"><div style="color:red">${error}</div></c:if>

<!-- Month selector -->
<form method="get" action="${pageContext.request.contextPath}/monthly-needs">
    Select month:
    <input type="month" name="month" value="${month.format(java.time.format.DateTimeFormatter.ofPattern('yyyy-MM'))}"/>
    <button type="submit">Go</button>
</form>

<!-- Add new need -->
<h3>Add a required product</h3>
<form method="post" action="${pageContext.request.contextPath}/monthly-needs">
    <input type="hidden" name="action" value="create"/>
    <input type="hidden" name="month" value="${month.format(java.time.format.DateTimeFormatter.ofPattern('yyyy-MM'))}"/>
    Product: <input name="product" required/> |
    Price: <input name="price" required/> |
    Qty: <input name="quantity" value="1" style="width:50px;"/> |
    Note: <input name="note"/>
    <button type="submit">Add</button>
</form>

<h3>Summary</h3>
<p>Total required: <strong>${totalRequired}</strong></p>
<p>Total purchased: <strong>${totalPurchased}</strong></p>
<p>Remaining to save: <strong>${remaining}</strong></p>

<h3>Items</h3>
<c:if test="${empty needs}">
    <p>No items for this month.</p>
</c:if>

<c:forEach var="n" items="${needs}">
    <div style="border:1px solid #ddd;padding:8px;margin:8px 0;">
        <strong>${n.product}</strong> — Price: ${n.price} × ${n.quantity} = ${n.totalCost}<br/>
        Note: ${n.note} <br/>
        Purchased: <c:choose><c:when test="${n.purchased}">Yes</c:when><c:otherwise>No</c:otherwise></c:choose><br/>

        <!-- Mark purchased/unpurchased -->
        <form method="post" action="${pageContext.request.contextPath}/monthly-needs" style="display:inline;">
            <input type="hidden" name="action" value="mark"/>
            <input type="hidden" name="id" value="${n.id}"/>
            <input type="hidden" name="month" value="${month.format(java.time.format.DateTimeFormatter.ofPattern('yyyy-MM'))}"/>
            <input type="hidden" name="purchased" value="${!n.purchased}"/>
            <button type="submit">${n.purchased ? 'Mark as not purchased' : 'Mark as purchased'}</button>
        </form>

        <!-- Delete -->
        <form method="post" action="${pageContext.request.contextPath}/monthly-needs" style="display:inline;margin-left:6px;">
            <input type="hidden" name="action" value="delete"/>
            <input type="hidden" name="id" value="${n.id}"/>
            <input type="hidden" name="month" value="${month.format(java.time.format.DateTimeFormatter.ofPattern('yyyy-MM'))}"/>
            <button type="submit" onclick="return confirm('Delete this item?')">Delete</button>
        </form>

        <!-- Quick inline edit (simple) -->
        <details style="margin-top:6px;">
            <summary>Edit</summary>
            <form method="post" action="${pageContext.request.contextPath}/monthly-needs">
                <input type="hidden" name="action" value="update"/>
                <input type="hidden" name="id" value="${n.id}"/>
                Product: <input name="product" value="${n.product}"/><br/>
                Price: <input name="price" value="${n.price}"/><br/>
                Qty: <input name="quantity" value="${n.quantity}" style="width:60px;"/><br/>
                Month: <input type="month" name="month" value="${month.format(java.time.format.DateTimeFormatter.ofPattern('yyyy-MM'))}"/><br/>
                Purchased:
                <select name="purchased">
                    <option value="false" ${!n.purchased ? 'selected' : ''}>No</option>
                    <option value="true" ${n.purchased ? 'selected' : ''}>Yes</option>
                </select><br/>
                Note: <input name="note" value="${n.note}"/><br/>
                <button type="submit">Save</button>
            </form>
        </details>
    </div>
</c:forEach>

<p><a href="dashboard.jsp">Back</a> | <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a></p>
</body>
</html>