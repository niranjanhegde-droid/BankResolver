package com.bankresolve.controller;
import com.bankresolve.dao.IncidentDAO;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
@WebServlet("/admin/incident")
public class AdminIncidentServlet extends HttpServlet {
    private final IncidentDAO dao = new IncidentDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(rq.getParameter("id")); Map<String, Object> i = dao.get(id);
            if (i == null) { rs.sendError(404); return; }
            rq.setAttribute("i", i); rq.setAttribute("linked", dao.linked(id)); rq.setAttribute("candidates", dao.candidates(id));
            rq.setAttribute("csrf", Csrf.token(rq.getSession())); HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); s.removeAttribute("flash");
        } catch (NumberFormatException e) { rs.sendError(400); return; } catch (java.sql.SQLException e) { rs.sendError(500); return; }
        rq.getRequestDispatcher("/WEB-INF/views/incident-details.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user"); String flash = "Done.";
        try {
            int id = Integer.parseInt(rq.getParameter("id")); String a = rq.getParameter("action");
            if ("link".equals(a)) { dao.link(id, Integer.parseInt(rq.getParameter("complaintId")), u.getId()); flash = "Complaint linked."; }
            else if ("unlink".equals(a)) { dao.unlink(id, Integer.parseInt(rq.getParameter("complaintId")), u.getId()); flash = "Complaint unlinked."; }
            else if ("update".equals(a)) { String e = dao.update(id, rq.getParameter("status"), rq.getParameter("resolution"), u.getId()); flash = e == null ? "Incident updated and affected customers notified." : e; }
            rq.getSession().setAttribute("flash", flash); rs.sendRedirect(rq.getContextPath() + "/admin/incident?id=" + id);
        } catch (Exception e) { rs.sendError(400); }
    }
}
