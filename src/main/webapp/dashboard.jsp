<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.financeapp.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>
<html>
<head><title>Dashboard - Pocket Manager</title></head>
<body>
<h2>Welcome, <%= user.getUsername() %></h2>
<ul>
  <li><a href="<%=request.getContextPath()%>/goals">My Goals</a></li>
  <li><a href="<%=request.getContextPath()%>/monthly-needs">Monthly Needs</a></li>
  <li><a href="<%=request.getContextPath()%>/yearly-summary">Yearly Summary</a></li>
  <li><a href="<%=request.getContextPath()%>/auth?action=logout">Logout</a></li>
</ul>
</body>
</html>