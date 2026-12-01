package com.bookstore.listener;
import com.bookstore.model.Book;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class AppListener implements ServletContextListener, HttpSessionListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        List<Book> books = new ArrayList<>();
        books.add(new Book(1, "Head First Java", "Kathy Sierra", 650));
        books.add(new Book(2, "Effective Java", "Joshua Bloch", 720));
        books.add(new Book(3, "Clean Code", "Robert Martin", 590));
        books.add(new Book(4, "Introduction to Algorithms", "Thomas Cormen", 950));
        ctx.setAttribute("catalogue", books);
        ctx.setAttribute("activeUsers", new AtomicInteger(0));
        ctx.setAttribute("visitCount", new AtomicInteger(0));
        System.out.println("[AppListener] Book catalogue and counters initialized.");
    }
    @Override
    public void sessionCreated(HttpSessionEvent se) {
        AtomicInteger active = (AtomicInteger) se.getSession().getServletContext().getAttribute("activeUsers");
        if (active != null) active.incrementAndGet();
    }
    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        AtomicInteger active = (AtomicInteger) se.getSession().getServletContext().getAttribute("activeUsers");
        if (active != null && active.get() > 0) active.decrementAndGet();
    }
}
