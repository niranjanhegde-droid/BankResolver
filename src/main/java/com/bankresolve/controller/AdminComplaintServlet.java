package com.bankresolve.controller;
import com.bankresolve.dao.*;
import com.bankresolve.model.User;
import com.bankresolve.service.ComplaintPriorityService;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
@WebServlet("/admin/complaint")
public class AdminComplaintServlet extends HttpServlet {
    private final AdminDAO dao = new AdminDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(rq.getParameter("id")); Map<String, Object> c = dao.complaint(id);
            if (c == null) { rs.sendError(404); return; }
            rq.setAttribute("c", c); rq.setAttribute("officers", dao.officers()); rq.setAttribute("history", new ComplaintDAO().history(id)); rq.setAttribute("notes", new OfficerDAO().notes(id));
            rq.setAttribute("csrf", Csrf.token(rq.getSession())); HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); s.removeAttribute("flash");
        } catch (NumberFormatException e) { rs.sendError(400); return; } catch (java.sql.SQLException e) { rs.sendError(500); return; }
        rq.getRequestDispatcher("/WEB-INF/views/admin-complaint.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user"); String flash = "Done.";
        try {
            int id = Integer.parseInt(rq.getParameter("id")); String a = rq.getParameter("action");
            if ("assign".equals(a)) { String e = dao.assign(id, Integer.parseInt(rq.getParameter("officerId")), u.getId()); flash = e == null ? "Complaint assigned." : e; }
            else if ("priority".equals(a)) {
                String p = rq.getParameter("priority");
                if (!Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL").contains(p)) flash = "Invalid priority.";
                else { dao.setPriority(id, p, new SlaSettingsDAO().hours(p), u.getId()); flash = "Priority updated and SLA deadline recalculated."; }
            } else if ("status".equals(a)) { String e = dao.adminStatus(id, rq.getParameter("status"), rq.getParameter("remarks"), u.getId()); flash = e == null ? "Status updated." : e; }
            rq.getSession().setAttribute("flash", flash);
            rs.sendRedirect(rq.getContextPath() + "/admin/complaint?id=" + id);
        } catch (Exception e) { rs.sendError(400); }
    }
}
