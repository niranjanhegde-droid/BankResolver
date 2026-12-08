package com.bankresolve.filter;
import com.bankresolve.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebFilter(urlPatterns = {"/customer/*", "/officer/*", "/admin/*"})
public class AuthFilter implements Filter {
    @Override public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain ch) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq; HttpServletResponse res = (HttpServletResponse) rs;
        HttpSession s = req.getSession(false);
        User u = s == null ? null : (User) s.getAttribute("user");
        if (u == null) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        String path = req.getServletPath();
        boolean ok = (path.startsWith("/customer") && u.getRole().equals("CUSTOMER"))
                  || (path.startsWith("/officer") && u.getRole().equals("OFFICER"))
                  || (path.startsWith("/admin") && u.getRole().equals("ADMIN"));
        if (!ok) { res.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        ch.doFilter(rq, rs);
    }
}
