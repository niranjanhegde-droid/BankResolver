package com.bankresolve.controller;
import com.bankresolve.dao.*;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
@WebServlet("/officer/investigation")
public class InvestigationServlet extends HttpServlet {
    private final OfficerDAO dao = new OfficerDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        User u = (User) rq.getSession().getAttribute("user");
        try {
            int id = Integer.parseInt(rq.getParameter("id"));
            Map<String, Object> c = dao.getAssigned(id, u.getId());
            if (c == null) { rs.sendError(404); return; }
            rq.setAttribute("c", c); rq.setAttribute("notes", dao.notes(id)); rq.setAttribute("history", new ComplaintDAO().history(id));
            rq.setAttribute("txn", dao.transactionFor((String) c.get("txn_ref"), ((Number) c.get("customer_id")).intValue()));
            rq.setAttribute("csrf", Csrf.token(rq.getSession()));
            HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); s.removeAttribute("flash");
        } catch (NumberFormatException e) { rs.sendError(400); return; } catch (java.sql.SQLException e) { rs.sendError(500); return; }
        rq.getRequestDispatcher("/WEB-INF/views/investigation.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user"); String flash;
        try {
            int id = Integer.parseInt(rq.getParameter("id")); String action = rq.getParameter("action");
            if ("note".equals(action)) {
                String n = rq.getParameter("note") == null ? "" : rq.getParameter("note").trim();
                flash = n.length() < 3 || n.length() > 2000 ? "Note must be 3-2000 characters." : dao.addNote(id, u.getId(), n) ? "Note added." : "Complaint is not assigned to you.";
            } else {
                String err = dao.changeStatus(id, u.getId(), rq.getParameter("status"), rq.getParameter("remarks"), rq.getParameter("resolution"));
                flash = err == null ? "Status updated." : err;
            }
            rq.getSession().setAttribute("flash", flash);
            rs.sendRedirect(rq.getContextPath() + "/officer/investigation?id=" + id);
        } catch (Exception e) { rs.sendError(400); }
    }
}
