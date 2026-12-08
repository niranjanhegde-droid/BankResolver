package com.bankresolve.filter;
import com.bankresolve.dao.NotificationDAO;
import com.bankresolve.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
/** Puts the unread-notification count on GET requests so the navigation bar can show a badge. */
@WebFilter(urlPatterns = {"/customer/*", "/officer/*", "/admin/*"})
public class NavFilter implements Filter {
    @Override public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain ch) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq; HttpSession s = req.getSession(false);
        Object u = s == null ? null : s.getAttribute("user");
        if (u instanceof User && "GET".equals(req.getMethod())) { try { req.setAttribute("unread", new NotificationDAO().unreadCount(((User) u).getId())); } catch (Exception ignored) { } }
        ch.doFilter(rq, rs);
    }
}
