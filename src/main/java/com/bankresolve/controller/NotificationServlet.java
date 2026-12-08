package com.bankresolve.controller;
import com.bankresolve.dao.NotificationDAO;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet({"/customer/notifications", "/officer/notifications", "/admin/notifications"})
public class NotificationServlet extends HttpServlet {
    private final NotificationDAO dao = new NotificationDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        User u = (User) rq.getSession().getAttribute("user");
        try { rq.setAttribute("items", dao.list(u.getId())); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.setAttribute("nav", u.getRole().toLowerCase()); rq.setAttribute("prefix", rq.getServletPath());
        rq.setAttribute("csrf", Csrf.token(rq.getSession()));
        rq.getRequestDispatcher("/WEB-INF/views/notifications.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user");
        try { String id = rq.getParameter("id"); dao.markRead(u.getId(), id == null || id.isBlank() ? null : Integer.valueOf(id)); } catch (Exception e) { rs.sendError(400); return; }
        rs.sendRedirect(rq.getContextPath() + rq.getServletPath());
    }
}
