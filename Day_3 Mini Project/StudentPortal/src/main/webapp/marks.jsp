<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Enter Student Marks</title></head>
<body>
    <jsp:include page="includes/header.jsp" />
    <div class="container">
        <h2>Enter Subject Marks (MVC Controller)</h2>

        <c:if test="${not empty requestScope.error}">
            <div class="alert-error"><c:out value="${requestScope.error}" /></div>
        </c:if>

        <c:choose>
            <c:when test="${empty applicationScope.studentList}">
                <p>No students registered yet. <a href="register.jsp">Register a student first</a>.</p>
            </c:when>
            <c:otherwise>
                <form action="saveMarks" method="post">
                    <div class="form-group">
                        <label>Select Student</label>
                        <select name="rollNo" required>
                            <c:forEach var="st" items="${applicationScope.studentList}">
                                <option value="${st.rollNo}">
                                    Roll ${st.rollNo} - ${st.name} (${st.department})
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Advanced Java (Out of 100)</label>
                        <input type="number" name="sub1" min="0" max="100" required>
                    </div>
                    <div class="form-group">
                        <label>Data Structures (Out of 100)</label>
                        <input type="number" name="sub2" min="0" max="100" required>
                    </div>
                    <div class="form-group">
                        <label>Operating Systems (Out of 100)</label>
                        <input type="number" name="sub3" min="0" max="100" required>
                    </div>
                    <button type="submit" class="btn">Calculate &amp; Save Marks</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</body>
</html>
