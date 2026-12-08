package com.bankresolve.controller;
import com.bankresolve.dao.AccountDAO;
import com.bankresolve.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.mindrot.jbcrypt.BCrypt;
@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {
    private void show(HttpServletRequest rq, HttpServletResponse rs, String token) throws ServletException, IOException {
        boolean valid = false;
        try { valid = token != null && !token.isBlank() && new AccountDAO().validReset(TokenUtil.sha256(token)); } catch (Exception ignored) { }
        rq.setAttribute("valid", valid); rq.setAttribute("token", token); rq.setAttribute("csrf", Csrf.token(rq.getSession()));
        rq.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(rq, rs);
    }
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException { show(rq, rs, rq.getParameter("token")); }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        String token = rq.getParameter("token"), pw = rq.getParameter("password"), cf = rq.getParameter("confirm");
        if (pw == null || pw.length() < 8) { rq.setAttribute("error", "Password must be at least 8 characters."); show(rq, rs, token); return; }
        if (!pw.equals(cf)) { rq.setAttribute("error", "Passwords do not match."); show(rq, rs, token); return; }
        try {
            if (token != null && new AccountDAO().consumeReset(TokenUtil.sha256(token), BCrypt.hashpw(pw, BCrypt.gensalt(12)))) { rs.sendRedirect(rq.getContextPath() + "/login?reset=1"); return; }
        } catch (Exception e) { rq.setAttribute("error", "Service unavailable. Please try again."); show(rq, rs, token); return; }
        show(rq, rs, token);   // invalid/expired token
    }
}
