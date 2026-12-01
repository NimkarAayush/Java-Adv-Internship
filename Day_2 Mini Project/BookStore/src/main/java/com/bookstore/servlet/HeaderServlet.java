package com.bookstore.servlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;

public class HeaderServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        PrintWriter out = resp.getWriter();
        String storeName = getServletContext().getInitParameter("storeName");
        HttpSession session = req.getSession(false);
        String user = (session != null) ? (String) session.getAttribute("user") : null;
        out.println("<div style='background:#2c3e50; color:white; padding:12px 20px; font-family:Arial, sans-serif; display:flex; justify-content:space-between; align-items:center;'>");
        out.println("  <div><strong>" + (storeName != null ? storeName : "BookStore") + "</strong></div><div>");
        out.println("  <a href='" + resp.encodeURL("home") + "' style='color:white; margin-right:15px;'>Home</a>");
        if (user != null) {
            out.println("  <a href='" + resp.encodeURL("catalog") + "' style='color:white; margin-right:15px;'>Catalogue</a>");
            out.println("  <a href='" + resp.encodeURL("cart") + "' style='color:white; margin-right:15px;'>Cart</a>");
            out.println("  <span style='margin-right:15px; color:#f1c40f;'>Hi, " + user + "</span>");
            out.println("  <a href='" + resp.encodeURL("logout") + "' style='color:#e74c3c;'>Logout</a>");
        } else {
            out.println("  <a href='" + resp.encodeURL("login") + "' style='color:white;'>Login</a>");
        }
        out.println("</div></div><hr style='margin:0 0 20px 0;'>");
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { doGet(req, resp); }
}

