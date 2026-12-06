<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Student Registration</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="js/validation.js"></script>
</head>
<body>
<div class="navbar">
    <strong>TCET Course Portal</strong>
    <div><a href="login.jsp">Login</a></div>
</div>
<div class="container card-narrow">
    <h2>Student Registration</h2>
    <div id="clientError" class="alert alert-error" style="display:none;"></div>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <form id="registerForm" action="register" method="post">
        <div class="form-group">
            <label>Full Name</label>
            <input type="text" id="name" name="name" required>
        </div>
        <div class="form-group">
            <label>Email</label>
            <input type="email" id="email" name="email" required>
        </div>
        <div class="form-group">
            <label>Password (min 6 chars)</label>
            <input type="password" id="password" name="password" required>
        </div>
        <div class="form-group">
            <label>Mobile Number (10 digits)</label>
            <input type="text" id="mobile" name="mobile" maxlength="10" required>
        </div>
        <button type="submit" class="btn" style="width:100%;">Create Account</button>
    </form>
</div>
</body>
</html>