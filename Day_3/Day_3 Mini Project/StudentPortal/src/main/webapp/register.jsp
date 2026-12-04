<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Student Registration</title></head>
<body>
    <jsp:include page="includes/header.jsp" />
    <div class="container">
        <h2>Student Registration</h2>

        <c:if test="${not empty requestScope.error}">
            <div class="alert-error"><c:out value="${requestScope.error}" /></div>
        </c:if>

        <form action="registerStudent" method="post">
            <div class="form-group">
                <label>Roll Number</label>
                <input type="text" name="rollNo" placeholder="e.g., 58" required>
            </div>
            <div class="form-group">
                <label>Full Name</label>
                <input type="text" name="name" placeholder="e.g., Aayush Nimkar" required>
            </div>
            <div class="form-group">
                <label>College Email</label>
                <input type="email" name="email" placeholder="e.g., 1032250655@tcetmumbai.in" required>
            </div>
            <div class="form-group">
                <label>Department</label>
                <select name="department">
                    <option value="Computer Engineering">Computer Engineering</option>
                    <option value="Information Technology">Information Technology</option>
                    <option value="AI & DS">AI &amp; DS</option>
                    <option value="EXTC">EXTC</option>
                </select>
            </div>
            <button type="submit" class="btn">Register Student</button>
        </form>
    </div>
</body>
</html>
