<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Available Courses</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="js/validation.js"></script>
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
    <h2>Available Courses</h2>
    <c:if test="${not empty sessionScope.flashMsg}">
        <div class="alert alert-success">${sessionScope.flashMsg}</div>
        <c:remove var="flashMsg" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-error">${sessionScope.flashError}</div>
        <c:remove var="flashError" scope="session"/>
    </c:if>
    <c:if test="${not empty param.error}">
        <div class="alert alert-error">${param.error}</div>
    </c:if>
    <form action="courses" method="get" class="filter-bar">
        <div style="flex:1;">
            <label>Availability Filter</label>
            <select name="filter">
                <option value="all" ${param.filter == 'all' ? 'selected' : ''}>All Courses</option>
                <option value="available" ${param.filter == 'available' ? 'selected' : ''}>Available Seats Only (&gt; 0)</option>
            </select>
        </div>
        <div style="flex:1;">
            <label>Duration Filter</label>
            <input type="text" name="duration" placeholder="e.g. 8 Weeks" value="${param.duration}">
        </div>
        <div style="flex:1;">
            <label>Sort By</label>
            <select name="sortBy">
                <option value="name" ${param.sortBy == 'name' ? 'selected' : ''}>Course Name (A-Z)</option>
                <option value="seats" ${param.sortBy == 'seats' ? 'selected' : ''}>Available Seats (High-Low)</option>
                <option value="duration" ${param.sortBy == 'duration' ? 'selected' : ''}>Duration</option>
            </select>
        </div>
        <div>
            <button type="submit" class="btn">Apply</button>
            <a href="courses" class="btn btn-secondary">Reset</a>
        </div>
    </form>
    <table>
        <thead>
            <tr>
                <th>Course Name</th>
                <th>Instructor</th>
                <th>Duration</th>
                <th>Seats (Avail / Total)</th>
                <th>Live Check (AJAX)</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="c" items="${courseList}">
                <tr>
                    <td><strong>${c.name}</strong></td>
                    <td>${c.instructor}</td>
                    <td>${c.duration}</td>
                    <td id="seats-${c.id}">
                        <c:choose>
                            <c:when test="${c.availableSeats > 0}">
                                <span class="badge-open">${c.availableSeats} / ${c.totalSeats}</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge-full">0 / ${c.totalSeats} (Full)</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <button type="button" class="btn btn-secondary check-seats-btn" data-id="${c.id}">Refresh Seats</button>
                    </td>
                    <td>
                        <form action="enroll" method="post" style="margin:0;">
                            <input type="hidden" name="courseId" value="${c.id}">
                            <button type="submit" class="btn" ${c.availableSeats == 0 ? 'disabled' : ''}>
                                ${c.availableSeats == 0 ? 'Full' : 'Register'}
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>