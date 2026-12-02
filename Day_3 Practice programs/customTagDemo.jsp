<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="demo" uri="http://demo.com/tags" %>
<!DOCTYPE html>
<html>
<body>
    <h2>Custom Tag Demo</h2>
    <p><demo:hello name="Aayush" /></p>
    <p><demo:hello name="${empty param.user ? 'Intern' : param.user}" /></p>
</body>
</html>