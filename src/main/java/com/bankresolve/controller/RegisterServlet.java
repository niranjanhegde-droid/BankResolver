package com.bankresolve.controller;
import com.bankresolve.dao.UserDAO;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        rq.setAttribute("csrf", Csrf.token(rq.getSession()));
        rq.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        String name = rq.getParameter("fullName"), email = rq.getParameter("email"), pw = rq.getParameter("password"), phone = rq.getParameter("phone");
        String err = null;
        if (name == null || name.trim().length() < 2) err = "Enter your full name.";
        else if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) err = "Enter a valid email.";
        else if (pw == null || pw.length() < 8) err = "Password must be at least 8 characters.";
        else if (phone != null && !phone.isBlank() && !phone.matches("\\d{10}")) err = "Phone must be 10 digits.";
        if (err == null) {
            try {
                dao.registerCustomer(name.trim(), email.trim().toLowerCase(), BCrypt.hashpw(pw, BCrypt.gensalt(12)), phone);
                rs.sendRedirect(rq.getContextPath() + "/login?registered=1"); return;
            } catch (SQLException e) { err = e.getErrorCode() == 1062 ? "That email is already registered." : "Database error. Please try again."; }
        }
        rq.setAttribute("error", err); doGet(rq, rs);
    }
}
