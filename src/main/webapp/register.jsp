<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Register - Pocket Manager</title></head>
<body>
<h2>Register</h2>
<c:if test="${not empty error}"><div style="color:red">${error}</div></c:if>
<form method="post" action="${pageContext.request.contextPath}/auth">
    <input type="hidden" name="action" value="register"/>
    Username: <input name="username"/><br/>
    Email: <input name="email"/><br/>
    Password: <input type="password" name="password"/><br/>
    <button type="submit">Register</button>
</form>
<p><a href="login.jsp">Login</a></p>
</body>
</html>