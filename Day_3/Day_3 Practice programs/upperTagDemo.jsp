<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="my" uri="http://example.com/tags/my" %>
<!DOCTYPE html>
<html>
<body>
    <c:if test="${empty sessionScope.user}">
        <c:set var="user" value="Aayush" scope="session" />
    </c:if>

    <h2>Body Content Custom Tag Demo</h2>
    <p><my:hello name="Asha" /></p>
    <p><my:hello name="${sessionScope.user}" /></p>
    <p><my:upper>this text becomes capital letters</my:upper></p>
</body>
</html>