package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.model.Course;
import com.college.model.Registration;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            List<Course> courses = courseDAO.getAllCourses();
            List<Registration> allRegistrations = registrationDAO.getAllRegistrations();

            // Collections + Streams: Course-wise registration count report
            Map<String, Long> courseReport = allRegistrations.stream()
                    .collect(Collectors.groupingBy(Registration::getCourseName, Collectors.counting()));

            req.setAttribute("courses", courses);
            req.setAttribute("registrations", allRegistrations);
            req.setAttribute("courseReport", courseReport);

            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException("Error loading admin dashboard", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        try {
            if ("add".equals(action)) {
                String name = req.getParameter("name");
                String instructor = req.getParameter("instructor");
                String duration = req.getParameter("duration");
                int totalSeats = Integer.parseInt(req.getParameter("totalSeats"));

                Course c = new Course(name, instructor, duration, totalSeats, totalSeats);
                courseDAO.addCourse(c);

            } else if ("update".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                String name = req.getParameter("name");
                String instructor = req.getParameter("instructor");
                String duration = req.getParameter("duration");
                int totalSeats = Integer.parseInt(req.getParameter("totalSeats"));
                int availableSeats = Integer.parseInt(req.getParameter("availableSeats"));

                Course c = new Course(name, instructor, duration, totalSeats, availableSeats);
                c.setId(id);
                courseDAO.updateCourse(c);

            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                courseDAO.deleteCourse(id);
            }

            res.sendRedirect(req.getContextPath() + "/admin/dashboard?msg=Action+completed+successfully");
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Error managing course", e);
        }
    }
}