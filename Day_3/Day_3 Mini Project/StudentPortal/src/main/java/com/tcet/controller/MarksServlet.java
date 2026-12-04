package com.tcet.controller;

import com.tcet.model.Student;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/saveMarks")
public class MarksServlet extends HttpServlet {

    @SuppressWarnings("unchecked")
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String rollNo = request.getParameter("rollNo");

        try {
            int sub1 = Integer.parseInt(request.getParameter("sub1"));
            int sub2 = Integer.parseInt(request.getParameter("sub2"));
            int sub3 = Integer.parseInt(request.getParameter("sub3"));

            if (sub1 < 0 || sub1 > 100 || sub2 < 0 || sub2 > 100 || sub3 < 0 || sub3 > 100) {
                request.setAttribute("error", "Marks must be between 0 and 100.");
                request.getRequestDispatcher("/marks.jsp").forward(request, response);
                return;
            }

            List<Student> studentList = (List<Student>) getServletContext().getAttribute("studentList");
            if (studentList != null) {
                for (Student s : studentList) {
                    if (s.getRollNo().equals(rollNo)) {
                        s.calculateResult(sub1, sub2, sub3);
                        request.getSession().setAttribute("flashMessage", "Marks updated for " + s.getName() + "!");
                        response.sendRedirect("dashboard.jsp");
                        return;
                    }
                }
            }

            request.setAttribute("error", "Selected student not found.");
            request.getRequestDispatcher("/marks.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Please enter valid integer marks.");
            request.getRequestDispatcher("/marks.jsp").forward(request, response);
        }
    }
}
