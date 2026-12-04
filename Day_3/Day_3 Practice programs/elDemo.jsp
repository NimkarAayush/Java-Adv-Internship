<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<body>
    <%-- Servlet earlier did: request.setAttribute("student", studentObject) --%>
    <h3>Student: ${student.name}</h3>
    <p>Marks: ${student.marks} (${student.marks >= 40 ? "Pass" : "Fail"})</p>
    <p>Logged in as: ${sessionScope.user}</p>

    <p>City entered: ${param.city}</p>
    <a href="${pageContext.request.contextPath}/list">Back to list</a>

    <c:if test="${empty student}">
        <p style="color:red;">No student found</p>
    </c:if>
</body>
</html>