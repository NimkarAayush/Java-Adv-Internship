<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>My Registered Courses</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="navbar">
    <strong>Welcome, ${sessionScope.user.name}</strong>
    <div>
        <a href="courses">Available Courses</a>
        <a href="mycourses">My Courses</a>
        <a href="logout">Logout</a>
    </div>
</div>
<div class="container">
    <h2>My Registered Courses</h2>
    <c:choose>
        <c:when test="${empty myCourses}">
            <p>You have not registered for any courses yet. <a href="courses">Browse courses</a>.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Course Name</th>
                        <th>Instructor</th>
                        <th>Duration</th>
                        <th>Registered On</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="r" items="${myCourses}">
                        <tr>
                            <td><strong>${r.courseName}</strong></td>
                            <td>${r.instructor}</td>
                            <td>${r.duration}</td>
                            <td>${r.registrationDate}</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>