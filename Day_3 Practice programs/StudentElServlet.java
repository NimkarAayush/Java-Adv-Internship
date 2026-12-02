import com.demo.Student;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;

@WebServlet("/student-el")
public class StudentElServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Store logged-in user in Session scope
        HttpSession session = req.getSession();
        session.setAttribute("user", "Aayush");

        // 2. Store Student bean in Request scope (unless ?empty=true is passed to test <c:if>)
        if (!"true".equals(req.getParameter("empty"))) {
            Student studentObject = new Student();
            studentObject.setName("Aayush");
            studentObject.setMarks(88);
            req.setAttribute("student", studentObject);
        }

        // 3. Forward to the JSP view
        req.getRequestDispatcher("/elDemo.jsp").forward(req, resp);
    }
}