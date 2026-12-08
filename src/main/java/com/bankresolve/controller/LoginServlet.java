package com.bankresolve.controller;
import com.bankresolve.dao.UserDAO;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.mindrot.jbcrypt.BCrypt;
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        rq.setAttribute("csrf", Csrf.token(rq.getSession()));
        rq.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        String email = rq.getParameter("email") == null ? "" : rq.getParameter("email").trim().toLowerCase();
        String pw = rq.getParameter("password") == null ? "" : rq.getParameter("password");
        try {
            User u = dao.findByEmail(email);
            if (u == null || !"ACTIVE".equals(u.getStatus()) || !BCrypt.checkpw(pw, u.getPasswordHash())) {
                dao.audit(null, "LOGIN_FAILED", "email=" + email);
                rq.setAttribute("error", "Invalid email or password."); doGet(rq, rs); return;
            }
            rq.changeSessionId();
            rq.getSession().setAttribute("user", u);
            dao.audit(u.getId(), "LOGIN", "role=" + u.getRole());
            rs.sendRedirect(rq.getContextPath() + "/" + u.getRole().toLowerCase() + "/dashboard");
        } catch (Exception e) { rq.setAttribute("error", "Database unavailable. Please try again."); doGet(rq, rs); }
    }
}
