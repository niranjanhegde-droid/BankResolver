package com.bankresolve.controller;
import com.bankresolve.dao.AuditLogDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/admin/audit-logs")
public class AdminAuditServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { AuditLogDAO d = new AuditLogDAO(); rq.setAttribute("logs", d.list(rq.getParameter("action"))); rq.setAttribute("actions", d.actions()); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.getRequestDispatcher("/WEB-INF/views/audit-logs.jsp").forward(rq, rs);
    }
}
