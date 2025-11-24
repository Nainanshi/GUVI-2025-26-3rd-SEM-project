<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.time.LocalDate, java.time.format.TextStyle, java.util.Locale, com.financeapp.model.MonthlySummary" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    com.financeapp.model.User user = (com.financeapp.model.User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<MonthlySummary> months = (List<MonthlySummary>) request.getAttribute("months");
    Integer year = (Integer) request.getAttribute("year");
    java.math.BigDecimal totalSavings = (java.math.BigDecimal) request.getAttribute("totalSavings");
    java.math.BigDecimal totalExpenditure = (java.math.BigDecimal) request.getAttribute("totalExpenditure");
    java.math.BigDecimal net = (java.math.BigDecimal) request.getAttribute("net");
%>
<html>
<head>
    <title>Yearly Summary - Pocket Manager</title>
    <style>
        table { border-collapse: collapse; width: 100%; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: right; }
        th { background: #f2f2f2; text-align: center; }
        td.left { text-align: left; }
    </style>
</head>
<body>
<h2>Yearly Summary for <%= user.getUsername() %></h2>

<form method="get" action="${pageContext.request.contextPath}/yearly-summary">
    Year: <input type="number" name="year" value="${year}" min="2000" max="2100"/>
    <button type="submit">Show</button>
</form>

<h3>Totals for <%= year %></h3>
<p>Total savings (contributions): <strong>${totalSavings}</strong></p>
<p>Total expenditures (purchased monthly needs): <strong>${totalExpenditure}</strong></p>
<p>Net (savings - expenditures): <strong>${net}</strong></p>

<h3>Monthly breakdown</h3>
<table>
    <tr>
        <th>Month</th>
        <th>Total Savings</th>
        <th>Total Expenditure</th>
        <th>Net</th>
    </tr>
    <c:forEach var="m" items="${months}">
        <tr>
            <td class="left">${m.month}</td>
            <td>${m.totalSavings}</td>
            <td>${m.totalExpenditure}</td>
            <td>${m.net}</td>
        </tr>
    </c:forEach>
</table>

<p><a href="dashboard.jsp">Back</a> | <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a></p>
</body>
</html>