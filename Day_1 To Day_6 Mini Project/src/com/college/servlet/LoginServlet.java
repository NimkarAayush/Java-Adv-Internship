package com.college.servlet;

import com.college.dao.StudentDAO;
import com.college.model.Student;
import com.college.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || password == null || email.trim().isEmpty() || password.isEmpty()) {
            req.setAttribute("error", "Email and password are required.");
            req.getRequestDispatcher("login.jsp").forward(req, res);
            return;
        }

        try {
            String hashed = PasswordUtil.hashPassword(password);
            Student user = studentDAO.login(email.trim(), hashed);

            if (user != null) {
                HttpSession session = req.getSession(true);
                session.setAttribute("user", user);
                session.setMaxInactiveInterval(30 * 60); // 30 mins

                if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                    res.sendRedirect(req.getContextPath() + "/admin/dashboard");
                } else {
                    res.sendRedirect(req.getContextPath() + "/courses");
                }
            } else {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("login.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error during login", e);
        }
    }
}