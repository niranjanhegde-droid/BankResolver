package com.bankresolve.controller;
import com.bankresolve.dao.AccountDAO;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.mindrot.jbcrypt.BCrypt;
@WebServlet({"/customer/profile", "/officer/profile", "/admin/profile"})
public class ProfileServlet extends HttpServlet {
    private final AccountDAO dao = new AccountDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        User u = (User) rq.getSession().getAttribute("user");
        try { rq.setAttribute("p", dao.profile(u.getId())); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.setAttribute("nav", u.getRole().toLowerCase()); rq.setAttribute("prefix", rq.getServletPath()); rq.setAttribute("csrf", Csrf.token(rq.getSession()));
        HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); rq.setAttribute("flashOk", s.getAttribute("flashOk")); s.removeAttribute("flash"); s.removeAttribute("flashOk");
        rq.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user"); String a = rq.getParameter("action"), flash; boolean ok = false;
        try {
            if ("profile".equals(a)) {
                String name = t(rq.getParameter("fullName")), phone = t(rq.getParameter("phone")), addr = t(rq.getParameter("address"));
                if (name.length() < 2 || name.length() > 100) flash = "Enter your full name.";
                else if (!phone.isEmpty() && !phone.matches("\\d{10}")) flash = "Phone must be 10 digits.";
                else if (addr.length() > 255) flash = "Address is too long.";
                else { dao.updateProfile(u.getId(), "CUSTOMER".equals(u.getRole()), name, phone, addr); u.setFullName(name); flash = "Profile updated."; ok = true; }
            } else if ("password".equals(a)) {
                String cur = rq.getParameter("current") == null ? "" : rq.getParameter("current"), np = rq.getParameter("newPassword") == null ? "" : rq.getParameter("newPassword"), cf = rq.getParameter("confirm");
                String hash = dao.passwordHash(u.getId());
                if (hash == null || !BCrypt.checkpw(cur, hash)) flash = "Current password is incorrect.";
                else if (np.length() < 8) flash = "New password must be at least 8 characters.";
                else if (!np.equals(cf)) flash = "New passwords do not match.";
                else { dao.setPassword(u.getId(), BCrypt.hashpw(np, BCrypt.gensalt(12))); flash = "Password changed."; ok = true; }
            } else flash = "Unknown action.";
        } catch (java.sql.SQLException e) { flash = "Database error. Please try again."; }
        rq.getSession().setAttribute("flash", flash); rq.getSession().setAttribute("flashOk", ok);
        rs.sendRedirect(rq.getContextPath() + rq.getServletPath());
    }
    private static String t(String s) { return s == null ? "" : s.trim(); }
}
