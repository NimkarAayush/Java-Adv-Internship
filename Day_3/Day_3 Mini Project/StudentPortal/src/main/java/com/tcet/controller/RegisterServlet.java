package com.tcet.controller;

import com.tcet.model.Student;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/registerStudent")
public class RegisterServlet extends HttpServlet {

    @SuppressWarnings("unchecked")
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String rollNo = request.getParameter("rollNo").trim();
        String name = request.getParameter("name").trim();
        String email = request.getParameter("email").trim();
        String department = request.getParameter("department");

        ServletContext application = getServletContext();
        List<Student> studentList = (List<Student>) application.getAttribute("studentList");
        if (studentList == null) {
            studentList = new ArrayList<>();
            application.setAttribute("studentList", studentList);
        }

        for (Student s : studentList) {
            if (s.getRollNo().equalsIgnoreCase(rollNo)) {
                request.setAttribute("error", "Roll Number " + rollNo + " is already registered!");
                request.getRequestDispatcher("/register.jsp").forward(request, response);
                return;
            }
        }

        Student newStudent = new Student(rollNo, name, email, department);
        studentList.add(newStudent);

        request.getSession().setAttribute("flashMessage", "Student " + name + " (" + rollNo + ") registered successfully!");
        response.sendRedirect("dashboard.jsp");
    }
}
