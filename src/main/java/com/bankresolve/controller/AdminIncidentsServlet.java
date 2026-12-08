package com.bankresolve.controller;
import com.bankresolve.dao.*;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;
@WebServlet("/admin/incidents")
public class AdminIncidentsServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("incidents", new IncidentDAO().list()); rq.setAttribute("departments", new CatalogDAO().departments()); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.setAttribute("csrf", Csrf.token(rq.getSession())); HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); s.removeAttribute("flash");
        rq.getRequestDispatcher("/WEB-INF/views/incident-management.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user");
        String t = trim(rq.getParameter("title")), d = trim(rq.getParameter("description")), svc = trim(rq.getParameter("service")), sev = rq.getParameter("severity");
        try {
            if (t.length() < 5 || t.length() > 150 || d.length() < 10 || svc.isEmpty() || svc.length() > 60 || !Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL").contains(sev)) {
                rq.getSession().setAttribute("flash", "Enter a title (5+ chars), service, severity and description (10+ chars)."); rs.sendRedirect(rq.getContextPath() + "/admin/incidents"); return;
            }
            String dep = rq.getParameter("departmentId");
            int id = new IncidentDAO().create(t, d, svc, sev, dep == null || dep.isBlank() ? null : Integer.valueOf(dep), u.getId());
            rs.sendRedirect(rq.getContextPath() + "/admin/incident?id=" + id);
        } catch (Exception e) { rs.sendError(400); }
    }
    private static String trim(String s) { return s == null ? "" : s.trim(); }
}
