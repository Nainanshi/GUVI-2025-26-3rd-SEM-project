<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.financeapp.model.Goal" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    com.financeapp.model.User user = (com.financeapp.model.User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    List<Goal> goals = (List<Goal>) request.getAttribute("goals");
%>
<html>
<head><title>Goals - Pocket Manager</title></head>
<body>
<h2>Goals for <%= user.getUsername() %></h2>

<c:if test="${not empty error}"><div style="color:red">${error}</div></c:if>

<h3>Create a new goal</h3>
<form method="post" action="${pageContext.request.contextPath}/goals">
    Name: <input name="name" required/> <br/>
    Description: <input name="description"/><br/>
    Target Amount: <input name="targetAmount" required/> <br/>
    Target Date: <input type="date" name="targetDate"/><br/>
    Type:
    <select name="type">
        <option value="SHORT_TERM">Short-term</option>
        <option value="LONG_TERM">Long-term</option>
    </select><br/>
    <button type="submit">Create Goal</button>
</form>

<h3>Your goals</h3>
<c:if test="${empty goals}">
    <p>No goals yet. Create one above.</p>
</c:if>

<c:forEach var="g" items="${goals}">
    <div style="border:1px solid #ccc;padding:8px;margin:8px 0;">
        <strong>${g.name}</strong> (${g.type})<br/>
        Target: ${g.targetAmount} | Saved: ${g.savedAmount} | Progress: ${g.progressPercent}%<br/>
        <c:if test="${not empty g.targetDate}">Target date: ${g.targetDate}<br/></c:if>
        <c:if test="${not empty g.description}">Note: ${g.description}<br/></c:if>

        <form method="post" action="${pageContext.request.contextPath}/contribute" style="margin-top:6px;">
            <input type="hidden" name="goalId" value="${g.id}"/>
            Amount: <input name="amount" required/>
            Note: <input name="note"/>
            <button type="submit">Contribute</button>
        </form>
    </div>
</c:forEach>

<p><a href="dashboard.jsp">Back</a> | <a href="<%=request.getContextPath()%>/auth?action=logout">Logout</a></p>
</body>
</html>