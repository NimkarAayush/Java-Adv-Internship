import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.WebInitParam;
import java.io.*;

@WebServlet(
    urlPatterns = "/greet",
    initParams = @WebInitParam(name = "greeting", value = "Welcome")
)
public class GreetServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        // 1. ServletConfig (specific to this servlet)
        String g = getServletConfig().getInitParameter("greeting");
        out.println("<h2>" + g + "!</h2>");

        // 2. ServletContext (shared across the entire MyApp)
        ServletContext ctx = getServletContext();
        String app = ctx.getInitParameter("appName");
        out.println("<p>Application: " + app + "</p>");
        out.println("<p>Server: " + ctx.getServerInfo() + "</p>");
        out.println("<p>Real path: " + ctx.getRealPath("/") + "</p>");

        // Writes to Tomcat's localhost log file
        ctx.log("GreetServlet was called");
    }
}