package com.bookstore.servlet;
import com.bookstore.model.Book;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

public class CartServlet extends HttpServlet {
    @Override
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        List<Book> catalogue = (List<Book>) getServletContext().getAttribute("catalogue");
        String action = req.getParameter("action");
        if ("add".equals(action) || "remove".equals(action)) {
            int id;
            try { id = Integer.parseInt(req.getParameter("id")); }
            catch (NumberFormatException e) { resp.sendError(400, "Invalid Book ID"); return; }
            Book target = findBookById(catalogue, id);
            if (target == null) { resp.sendError(404, "Book not found"); return; }
            if ("add".equals(action)) cart.merge(id, 1, Integer::sum);
            else cart.remove(id);
            resp.sendRedirect(resp.encodeRedirectURL("cart"));
            return;
        }
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<html><body style='font-family:Arial, sans-serif; margin:0;'>");
        req.getRequestDispatcher("/header").include(req, resp);
        out.println("<div style='padding:20px;'><h2>Your Shopping Cart</h2>");
        if (cart == null || cart.isEmpty()) {
            out.println("<p>Your cart is empty. <a href='" + resp.encodeURL("catalog") + "'>Browse books</a>.</p>");
        } else {
            out.println("<table border='1' cellpadding='10' cellspacing='0' style='border-collapse:collapse; width:70%;'>");
            out.println("<tr style='background:#f2f2f2;'><th>Title</th><th>Price</th><th>Quantity</th><th>Subtotal</th><th>Action</th></tr>");
            double total = 0;
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Book b = findBookById(catalogue, entry.getKey());
                if (b != null) {
                    double sub = b.getPrice() * entry.getValue();
                    total += sub;
                    out.println("<tr><td>" + b.getTitle() + "</td><td>Rs. " + b.getPrice() + "</td><td>" + entry.getValue() + "</td><td>Rs. " + sub + "</td><td><a href='" + resp.encodeURL("cart?action=remove&id=" + b.getId()) + "' style='color:red;'>Remove</a></td></tr>");
                }
            }
            out.println("<tr><td colspan='3' align='right'><strong>Total:</strong></td><td colspan='2'><strong>Rs. " + total + "</strong></td></tr></table><br>");
            out.println("<form method='post' action='" + resp.encodeURL("checkout") + "'><button type='submit' style='padding:10px 20px; background:#27ae60; color:white; border:none; cursor:pointer;'>Proceed to Checkout</button></form>");
        }
        out.println("</div></body></html>");
    }
    private Book findBookById(List<Book> catalogue, int id) {
        if (catalogue == null) return null;
        for (Book b : catalogue) if (b.getId() == id) return b;
        return null;
    }
}
