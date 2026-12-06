package com.college.servlet;

import com.college.dao.StudentDAO;
import com.college.model.Student;
import com.college.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String mobile = req.getParameter("mobile");

        // Server-side validation
        if (name == null || name.trim().isEmpty() ||
            email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$") ||
            password == null || password.length() < 6 ||
            mobile == null || !mobile.matches("\\d{10}")) {
            req.setAttribute("error", "Invalid input! Ensure valid email, 6+ char password, and 10-digit mobile.");
            req.getRequestDispatcher("register.jsp").forward(req, res);
            return;
        }

        try {
            if (studentDAO.emailExists(email.trim())) {
                req.setAttribute("error", "Email is already registered.");
                req.getRequestDispatcher("register.jsp").forward(req, res);
                return;
            }

            String hashed = PasswordUtil.hashPassword(password);
            Student student = new Student(name.trim(), email.trim(), hashed, mobile.trim(), "STUDENT");

            if (studentDAO.registerStudent(student)) {
                res.sendRedirect("login.jsp?msg=Registration+successful!+Please+login.");
            } else {
                req.setAttribute("error", "Registration failed. Try again.");
                req.getRequestDispatcher("register.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error during registration", e);
        }
    }
}