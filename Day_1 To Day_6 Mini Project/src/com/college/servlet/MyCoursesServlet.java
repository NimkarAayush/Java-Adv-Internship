package com.college.servlet;

import com.college.dao.RegistrationDAO;
import com.college.model.Registration;
import com.college.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/mycourses")
public class MyCoursesServlet extends HttpServlet {
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        Student student = (Student) session.getAttribute("user");

        try {
            List<Registration> myCourses = registrationDAO.getCoursesByStudentId(student.getId());
            req.setAttribute("myCourses", myCourses);
            req.getRequestDispatcher("mycourses.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException("Error fetching registered courses", e);
        }
    }
}