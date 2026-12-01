package com.bookstore.servlet;
import com.bookstore.model.Book;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

public class CheckoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect(resp.encodeRedirectURL("cart"));
    }
    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        List<Book> catalogue = (List<Book>) getServletContext().getAttribute("catalogue");
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<html><body style='font-family:Arial, sans-serif; margin:0;'>");
        req.getRequestDispatcher("/header").include(req, resp);
        out.println("<div style='padding:20px;'><h2>Order Summary & Confirmation</h2>");
        if (cart == null || cart.isEmpty()) {
            out.println("<p>No items to checkout.</p>");
        } else {
            double total = 0;
            out.println("<ul>");
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                for (Book b : catalogue) {
                    if (b.getId() == entry.getKey()) {
                        double sub = b.getPrice() * entry.getValue();
                        total += sub;
                        out.println("<li>" + b.getTitle() + " (x" + entry.getValue() + ") - Rs. " + sub + "</li>");
                    }
                }
            }
            out.println("</ul><p><strong>Grand Total Paid: Rs. " + total + "</strong></p>");
            out.println("<p style='color:green;'>Thank you for your order! Your cart is now empty.</p>");
            cart.clear();
        }
        out.println("<a href='" + resp.encodeURL("catalog") + "'>Continue Shopping</a></div></body></html>");
    }
}
