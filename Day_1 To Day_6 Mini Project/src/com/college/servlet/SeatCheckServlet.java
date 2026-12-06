package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/seatCheck")
public class SeatCheckServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");

        try {
            int courseId = Integer.parseInt(req.getParameter("courseId"));
            Course c = courseDAO.getCourseById(courseId);
            if (c != null) {
                res.getWriter().write("{\"availableSeats\":" + c.getAvailableSeats() + ",\"totalSeats\":" + c.getTotalSeats() + "}");
            } else {
                res.getWriter().write("{\"error\":\"Course not found\"}");
            }
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"error\":\"Invalid request\"}");
        }
    }
}