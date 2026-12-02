<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="my" uri="http://example.com/tags/my" %>
<!DOCTYPE html>
<html>
<body>
    <h2>Classic Iteration Tag Demo</h2>
    <p><my:repeat times="3">Hi </my:repeat></p>
    <p><my:repeat times="${empty param.count ? 5 : param.count}">Java </my:repeat></p>
</body>
</html>