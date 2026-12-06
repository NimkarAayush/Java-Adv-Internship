package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/courses")
public class CourseServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String filter = req.getParameter("filter");     // "available" or "all"
        String duration = req.getParameter("duration"); // optional duration search
        String sortBy = req.getParameter("sortBy");     // "name", "seats", "duration"

        try {
            List<Course> courses = courseDAO.getAllCourses();

            // 1. Stream API Filtering
            if ("available".equalsIgnoreCase(filter)) {
                courses = courses.stream()
                        .filter(c -> c.getAvailableSeats() > 0)
                        .collect(Collectors.toList());
            }

            if (duration != null && !duration.trim().isEmpty()) {
                String query = duration.trim().toLowerCase();
                courses = courses.stream()
                        .filter(c -> c.getDuration().toLowerCase().contains(query))
                        .collect(Collectors.toList());
            }

            // 2. Comparator Sorting
            if ("seats".equalsIgnoreCase(sortBy)) {
                courses.sort(Comparator.comparingInt(Course::getAvailableSeats).reversed());
            } else if ("duration".equalsIgnoreCase(sortBy)) {
                courses.sort(Comparator.comparing(Course::getDuration, String.CASE_INSENSITIVE_ORDER));
            } else {
                courses.sort(Comparator.comparing(Course::getName, String.CASE_INSENSITIVE_ORDER));
            }

            req.setAttribute("courseList", courses);
            req.getRequestDispatcher("courses.jsp").forward(req, res);

        } catch (SQLException e) {
            throw new ServletException("Error loading courses", e);
        }
    }
}