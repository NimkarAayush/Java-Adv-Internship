import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/welcome")
public class WelcomeServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        req.getRequestDispatcher("/header").include(req, resp);
        out.println("<h3>Welcome, " + req.getAttribute("name") + "!</h3>");
        out.println("<p>Main page content</p>");
        req.getRequestDispatcher("/footer").include(req, resp);
    }
}