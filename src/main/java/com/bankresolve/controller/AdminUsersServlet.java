package com.bankresolve.controller;
import com.bankresolve.dao.AdminDAO;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.mindrot.jbcrypt.BCrypt;
@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {
    private final AdminDAO dao = new AdminDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("users", dao.users(rq.getParameter("role"))); rq.setAttribute("departments", new com.bankresolve.dao.CatalogDAO().departments()); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.setAttribute("csrf", Csrf.token(rq.getSession())); HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); s.removeAttribute("flash");
        rq.getRequestDispatcher("/WEB-INF/views/manage-users.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User me = (User) rq.getSession().getAttribute("user"); String a = rq.getParameter("action"), flash;
        try {
            if ("create".equals(a)) {
                String n = rq.getParameter("fullName"), e = rq.getParameter("email"), p = rq.getParameter("password");
                if (n == null || n.trim().length() < 2) flash = "Enter a name.";
                else if (e == null || !e.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) flash = "Enter a valid email.";
                else if (p == null || p.length() < 8) flash = "Password must be at least 8 characters.";
                else { String dp = rq.getParameter("departmentId"); dao.createOfficer(n.trim(), e.trim().toLowerCase(), BCrypt.hashpw(p, BCrypt.gensalt(12)), dp == null || dp.isBlank() ? null : Integer.valueOf(dp), "1".equals(rq.getParameter("senior")), me.getId()); flash = "Officer created."; }
            } else if ("status".equals(a)) {
                String st = rq.getParameter("status");
                if (!"ACTIVE".equals(st) && !"SUSPENDED".equals(st)) flash = "Invalid status."; else { dao.setUserStatus(Integer.parseInt(rq.getParameter("id")), st, me.getId()); flash = "Account updated."; }
            } else if ("officer".equals(a)) {
                String dp = rq.getParameter("departmentId");
                dao.setOfficerProfile(Integer.parseInt(rq.getParameter("id")), dp == null || dp.isBlank() ? null : Integer.valueOf(dp), "1".equals(rq.getParameter("senior")), me.getId()); flash = "Officer updated.";
            } else if ("delete".equals(a)) flash = dao.deleteUser(Integer.parseInt(rq.getParameter("id")), me.getId()) ? "Account deleted." : "This account has history and cannot be deleted. Suspend it instead.";
            else flash = "Unknown action.";
        } catch (java.sql.SQLException e) { flash = e.getErrorCode() == 1062 ? "That email already exists." : "Database error."; }
        catch (NumberFormatException e) { flash = "Invalid request."; }
        rq.getSession().setAttribute("flash", flash); rs.sendRedirect(rq.getContextPath() + "/admin/users");
    }
}
