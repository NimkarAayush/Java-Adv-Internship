<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login - Course Registration</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="js/validation.js"></script>
</head>
<body>
<div class="navbar">
    <strong>TCET Course Portal</strong>
    <div><a href="register.jsp">Register</a></div>
</div>
<div class="container card-narrow">
    <h2>Portal Login</h2>
    <div id="clientError" class="alert alert-error" style="display:none;"></div>
    <c:if test="${not empty param.msg}">
        <div class="alert alert-success">${param.msg}</div>
    </c:if>
    <c:if test="${not empty param.error}">
        <div class="alert alert-error">${param.error}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <form id="loginForm" action="login" method="post">
        <div class="form-group">
            <label>Email</label>
            <input type="email" id="email" name="email" required>
        </div>
        <div class="form-group">
            <label>Password</label>
            <input type="password" id="password" name="password" required>
        </div>
        <button type="submit" class="btn" style="width:100%;">Login</button>
    </form>
</div>
</body>
</html>