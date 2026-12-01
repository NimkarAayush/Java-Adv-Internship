package com.bookstore.servlet;
import com.bookstore.model.Book;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.List;

public class CatalogServlet extends HttpServlet {
    private String currency;
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        currency = config.getInitParameter("currency") != null ? config.getInitParameter("currency") : "Rs.";
        System.out.println("[CatalogServlet] Initialized with currency: " + currency);
    }
    @Override
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        List<Book> books = (List<Book>) getServletContext().getAttribute("catalogue");
        out.println("<html><body style='font-family:Arial, sans-serif; margin:0;'>");
        req.getRequestDispatcher("/header").include(req, resp);
        out.println("<div style='padding:20px;'><h2>Book Catalogue</h2>");
        out.println("<table border='1' cellpadding='10' cellspacing='0' style='border-collapse:collapse; width:70%;'>");
        out.println("<tr style='background:#f2f2f2;'><th>ID</th><th>Title</th><th>Author</th><th>Price</th><th>Action</th></tr>");
        if (books != null) {
            for (Book b : books) {
                out.println("<tr><td>" + b.getId() + "</td><td>" + b.getTitle() + "</td><td>" + b.getAuthor() + "</td><td>" + currency + " " + b.getPrice() + "</td><td><a href='" + resp.encodeURL("cart?action=add&id=" + b.getId()) + "'>Add to Cart</a></td></tr>");
            }
        }
        out.println("</table></div></body></html>");
    }
    @Override
    public void destroy() { System.out.println("[CatalogServlet] Destroyed."); }
}
