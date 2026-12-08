package com.bankresolve.controller;
import com.bankresolve.dao.*;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
@WebServlet("/customer/complaint")
public class ComplaintDetailsServlet extends HttpServlet {
    private final ComplaintDAO dao = new ComplaintDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        User u = (User) rq.getSession().getAttribute("user");
        try {
            int id = Integer.parseInt(rq.getParameter("id")); Integer cid = dao.customerId(u.getId());
            Map<String, Object> c = cid == null ? null : dao.getForCustomer(id, cid);
            if (c == null) { rs.sendError(404); return; }
            rq.setAttribute("c", c); rq.setAttribute("history", dao.history(id)); rq.setAttribute("feedback", new FeedbackDAO().forComplaint(id)); rq.setAttribute("csrf", Csrf.token(rq.getSession()));
            HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); s.removeAttribute("flash");
        } catch (NumberFormatException e) { rs.sendError(400); return; } catch (java.sql.SQLException e) { rs.sendError(500); return; }
        rq.getRequestDispatcher("/WEB-INF/views/complaint-details.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user");
        try {
            int id = Integer.parseInt(rq.getParameter("id")); Integer cid = dao.customerId(u.getId()); String a = rq.getParameter("action");
            if (cid != null && "reopen".equals(a)) dao.reopen(id, cid, u.getId());
            else if (cid != null && "reply".equals(a)) {
                String t = rq.getParameter("reply") == null ? "" : rq.getParameter("reply").trim();
                if (t.length() < 3 || t.length() > 230) rq.getSession().setAttribute("flash", "Reply must be 3-230 characters.");
                else rq.getSession().setAttribute("flash", dao.reply(id, cid, u.getId(), t) ? "Reply sent to your support officer." : "This complaint is not waiting for your reply.");
            } else if (cid != null && "feedback".equals(a)) {
                String cm = rq.getParameter("comments"); cm = cm == null ? "" : cm.trim(); if (cm.length() > 500) cm = cm.substring(0, 500);
                String err = new FeedbackDAO().submit(id, cid, u.getId(), Integer.parseInt(rq.getParameter("rating")), cm, "yes".equals(rq.getParameter("satisfied")));
                rq.getSession().setAttribute("flash", err == null ? "Thank you for your feedback." : err);
            }
            rs.sendRedirect(rq.getContextPath() + "/customer/complaint?id=" + id);
        } catch (Exception e) { rs.sendError(400); }
    }
}
