package com.bookstore.servlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.concurrent.atomic.AtomicInteger;

public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        AtomicInteger visits = (AtomicInteger) getServletContext().getAttribute("visitCount");
        AtomicInteger active = (AtomicInteger) getServletContext().getAttribute("activeUsers");
        out.println("<html><body style='font-family:Arial, sans-serif; margin:0;'>");
        req.getRequestDispatcher("/header").include(req, resp);
        out.println("<div style='padding:20px;'><h2>Welcome to the Online BookStore</h2>");
        out.println("<div style='background:#ecf0f1; padding:15px; border-radius:5px; width:300px;'>");
        out.println("<p><strong>Active Sessions:</strong> " + (active != null ? active.get() : 0) + "</p>");
        out.println("<p><strong>Total Home Page Visits:</strong> " + (visits != null ? visits.incrementAndGet() : 1) + "</p></div><br>");
        out.println("<a href='" + resp.encodeURL("catalog") + "'>Go to Book Catalogue &rarr;</a></div></body></html>");
    }
}
