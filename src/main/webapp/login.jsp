<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Login - Pocket Manager</title></head>
<body>
<h2>Login</h2>
<c:if test="${not empty msg}"><div style="color:green">${msg}</div></c:if>
<c:if test="${not empty error}"><div style="color:red">${error}</div></c:if>
<form method="post" action="${pageContext.request.contextPath}/auth">
    <input type="hidden" name="action" value="login"/>
    Username: <input name="username"/><br/>
    Password: <input type="password" name="password"/><br/>
    <button type="submit">Login</button>
</form>
<p><a href="register.jsp">Register</a></p>
</body>
</html>