<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="tcet" uri="/WEB-INF/tlds/tcet.tld" %>
<!DOCTYPE html>
<html>
<head><title>Student Results Dashboard</title></head>
<body>
    <jsp:include page="includes/header.jsp" />
    <div class="container">
        <h2>Registered Students &amp; Marks Report</h2>

        <c:if test="${not empty sessionScope.flashMessage}">
            <div class="alert-success">
                <c:out value="${sessionScope.flashMessage}" />
            </div>
            <c:remove var="flashMessage" scope="session" />
        </c:if>

        <c:choose>
            <c:when test="${empty applicationScope.studentList}">
                <p>No student records found. Click <strong>Register Student</strong> above to add records.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Roll No</th>
                            <th>Name &amp; Email</th>
                            <th>Department</th>
                            <th>Marks (Java / DS / OS)</th>
                            <th>Total &amp; %</th>
                            <th>Result Badge</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="s" items="${applicationScope.studentList}">
                            <tr>
                                <td><strong><c:out value="${s.rollNo}" /></strong></td>
                                <td>
                                    <c:out value="${s.name}" /><br>
                                    <small style="color:#64748b;"><c:out value="${s.email}" /></small>
                                </td>
                                <td><c:out value="${s.department}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${s.marksEntered}">
                                            ${s.sub1} / ${s.sub2} / ${s.sub3}
                                        </c:when>
                                        <c:otherwise>
                                            <em>Not entered</em>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${s.marksEntered}">
                                            ${s.total}/300 (<strong>${s.percentage}%</strong>)
                                        </c:when>
                                        <c:otherwise>-</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <tcet:badge status="${s.grade}" />
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</body>
</html>
