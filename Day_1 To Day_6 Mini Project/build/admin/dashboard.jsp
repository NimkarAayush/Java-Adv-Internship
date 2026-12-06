<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard - Course Management</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="navbar">
    <strong>Admin Panel (${sessionScope.user.name})</strong>
    <div>
        <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</div>
<div class="container">
    <c:if test="${not empty param.msg}">
        <div class="alert alert-success">${param.msg}</div>
    </c:if>
    <h2>Add New Course</h2>
    <form action="${pageContext.request.contextPath}/admin/dashboard" method="post" class="filter-bar">
        <input type="hidden" name="action" value="add">
        <div style="flex:2;">
            <label>Course Name</label>
            <input type="text" name="name" required>
        </div>
        <div style="flex:1.5;">
            <label>Instructor</label>
            <input type="text" name="instructor" required>
        </div>
        <div style="flex:1;">
            <label>Duration</label>
            <input type="text" name="duration" placeholder="e.g. 8 Weeks" required>
        </div>
        <div style="flex:1;">
            <label>Total Seats</label>
            <input type="number" name="totalSeats" min="1" required>
        </div>
        <div>
            <button type="submit" class="btn">Add Course</button>
        </div>
    </form>
    <h3>Manage Courses</h3>
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Course Name</th>
                <th>Instructor</th>
                <th>Duration</th>
                <th>Total Seats</th>
                <th>Available Seats</th>
                <th>Actions</th>
            </r>
        </thead>
        <tbody>
            <c:forEach var="c" items="${courses}">
                <tr>
                    <form action="${pageContext.request.contextPath}/admin/dashboard" method="post">
                        <td>${c.id}<input type="hidden" name="id" value="${c.id}"></td>
                        <td><input type="text" name="name" value="${c.name}" required></td>
                        <td><input type="text" name="instructor" value="${c.instructor}" required></td>
                        <td><input type="text" name="duration" value="${c.duration}" required></td>
                        <td><input type="number" name="totalSeats" value="${c.totalSeats}" min="1" required></td>
                        <td><input type="number" name="availableSeats" value="${c.availableSeats}" min="0" required></td>
                        <td style="white-space:nowrap;">
                            <button type="submit" name="action" value="update" class="btn">Update</button>
                            <button type="submit" name="action" value="delete" class="btn btn-danger" onclick="return confirm('Delete this course?');">Delete</button>
                        </td>
                    </form>
                </tr>
            </c:forEach>
        </tbody>
    </table>
    <hr style="margin:30px 0;">
    <h3>Course-Wise Registration Report</h3>
    <table>
        <thead>
            <tr>
                <th>Course Name</th>
                <th>Total Enrolled Students</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="entry" items="${courseReport}">
                <tr>
                    <td><strong>${entry.key}</strong></td>
                    <td>${entry.value}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty courseReport}">
                <tr><td colspan="2">No enrollments recorded yet.</td></tr>
            </c:if>
        </tbody>
    </table>
    <hr style="margin:30px 0;">
    <h3>All Student Registrations</h3>
    <table>
        <thead>
            <tr>
                <th>Student Name</th>
                <th>Student Email</th>
                <th>Course Name</th>
                <th>Instructor</th>
                <th>Registration Date</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="r" items="${registrations}">
                <tr>
                    <td>${r.studentName}</td>
                    <td>${r.studentEmail}</td>
                    <td>${r.courseName}</td>
                    <td>${r.instructor}</td>
                    <td>${r.registrationDate}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty registrations}">
                <tr><td colspan="5">No student registrations yet.</td></tr>
            </c:if>
        </tbody>
    </table>
</div>
</body>
</html>