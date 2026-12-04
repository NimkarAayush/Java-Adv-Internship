<%@ page contentType="text/html; charset=UTF-8" import="java.util.Date" %>
<%!
    private int visitCount = 0;

    public void jspInit() {
        System.out.println("[TCET Portal] index.jsp initialized by container.");
    }

    public void jspDestroy() {
        System.out.println("[TCET Portal] index.jsp destroyed by container.");
    }
%>
<!DOCTYPE html>
<html>
<head><title>TCET Student Portal</title></head>
<body>
    <%@ include file="includes/header.jsp" %>
    <div class="container">
        <h2>Welcome to Student Registration &amp; Marks Management System</h2>
        <p>Built using <strong>Jakarta EE (JSP, Servlets, JSTL, EL, Custom Tags &amp; MVC)</strong>.</p>
        <hr>
        <p><strong>Server Time:</strong> <%= new Date() %></p>
        <p><strong>Portal Page Hits (Declaration Variable):</strong> <%= ++visitCount %></p>
        <br>
        <a href="register.jsp" class="btn">Start by Registering a Student &rarr;</a>
    </div>
</body>
</html>
