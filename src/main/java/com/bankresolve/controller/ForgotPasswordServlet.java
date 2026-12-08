package com.bankresolve.controller;
import com.bankresolve.dao.*;
import com.bankresolve.model.User;
import com.bankresolve.service.EmailService;
import com.bankresolve.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        rq.setAttribute("csrf", Csrf.token(rq.getSession()));
        rq.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        String email = rq.getParameter("email") == null ? "" : rq.getParameter("email").trim().toLowerCase();
        try {
            User u = email.isEmpty() ? null : new UserDAO().findByEmail(email);
            if (u != null && "ACTIVE".equals(u.getStatus())) {
                String token = TokenUtil.newToken(); new AccountDAO().createReset(u.getId(), TokenUtil.sha256(token));
                int port = rq.getServerPort(); boolean std = port == 80 || port == 443;
                String link = rq.getScheme() + "://" + rq.getServerName() + (std ? "" : ":" + port) + rq.getContextPath() + "/reset-password?token=" + token;
                if (EmailService.configured() && !email.endsWith(".demo")) {
                    try { EmailService.send(email, "BankResolve password reset", "Use this link within 30 minutes to reset your password:\n" + link + "\n\nIf you did not ask for this, ignore this email."); }
                    catch (Exception mailFailed) { System.out.println("[BankResolve] Mail failed; reset link for " + email + ": " + link); }
                } else System.out.println("[BankResolve] E-mail not configured; reset link for " + email + ": " + link);
            }
        } catch (Exception e) { rq.setAttribute("error", "Service unavailable. Please try again."); doGet(rq, rs); return; }
        rq.setAttribute("sent", true); doGet(rq, rs);   // same answer whether or not the account exists
    }
}
