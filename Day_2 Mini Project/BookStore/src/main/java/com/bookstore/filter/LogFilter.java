package com.bookstore.filter;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.time.LocalDateTime;

public class LogFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        System.out.println("[LogFilter] " + LocalDateTime.now() + " | " + req.getMethod() + " " + req.getRequestURI());
        chain.doFilter(request, response);
    }
}
