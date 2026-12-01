package com.bookstore.servlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.LinkedHashMap;

public class LoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        String savedUser = "";
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) if ("savedUser".equals(c.getName())) { savedUser = c.getValue(); break; }
        }
        String error = (String) req.getAttribute("error");
        out.println("<html><body style='font-family:Arial, sans-serif; margin:0;'>");
        req.getRequestDispatcher("/header").include(req, resp);
        out.println("<div style='padding:20px; max-width:350px;'><h2>Student Login</h2>");
        if (error != null) out.println("<p style='color:red;'>" + error + "</p>");
        out.println("<form method='post' action='" + resp.encodeURL("login") + "'>");
        out.println("Username:<br><input type='text' name='username' value='" + savedUser + "' required style='width:100%; padding:6px; margin:5px 0 12px 0;'><br>");
        out.println("Password:<br><input type='password' name='password' required style='width:100%; padding:6px; margin:5px 0 12px 0;'><br>");
        out.println("<label><input type='checkbox' name='remember' " + (!savedUser.isEmpty() ? "checked" : "") + "> Remember my username</label><br><br>");
        out.println("<button type='submit' style='padding:8px 16px;'>Login</button></form>");
        out.println("<p style='font-size:12px; color:#555;'>Demo Credentials: <b>student</b> / <b>java123</b></p></div></body></html>");
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String user = req.getParameter("username"), pass = req.getParameter("password");
        if ("student".equals(user) && "java123".equals(pass)) {
            HttpSession session = req.getSession();
            session.setAttribute("user", user);
            session.setAttribute("cart", new LinkedHashMap<Integer, Integer>());
            Cookie c = new Cookie("savedUser", req.getParameter("remember") != null ? user : "");
            c.setMaxAge(req.getParameter("remember") != null ? 7 * 24 * 60 * 60 : 0);
            resp.addCookie(c);
            resp.sendRedirect(resp.encodeRedirectURL("catalog"));
        } else {
            req.setAttribute("error", "Invalid username or password!");
            doGet(req, resp);
        }
    }
}
