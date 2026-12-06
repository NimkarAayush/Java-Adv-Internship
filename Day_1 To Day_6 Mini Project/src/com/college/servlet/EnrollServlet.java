package com.college.servlet;

import com.college.dao.RegistrationDAO;
import com.college.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/enroll")
public class EnrollServlet extends HttpServlet {
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        Student student = (Student) session.getAttribute("user");

        try {
            int courseId = Integer.parseInt(req.getParameter("courseId"));
            String result = registrationDAO.registerCourse(student.getId(), courseId);

            switch (result) {
                case "SUCCESS":
                    session.setAttribute("flashMsg", "Successfully registered for the course!");
                    break;
                case "ALREADY_REGISTERED":
                    session.setAttribute("flashError", "You are already registered for this course.");
                    break;
                case "NO_SEATS":
                    session.setAttribute("flashError", "Sorry, no seats are available for this course.");
                    break;
                default:
                    session.setAttribute("flashError", "Course not found.");
            }
            res.sendRedirect(req.getContextPath() + "/courses");

        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Invalid course ID.");
            res.sendRedirect(req.getContextPath() + "/courses");
        } catch (SQLException e) {
            throw new ServletException("Transaction failed during course registration", e);
        }
    }
}