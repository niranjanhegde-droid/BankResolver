package com.bankresolve.controller;
import com.bankresolve.dao.AdminDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try {
            AdminDAO d = new AdminDAO();
            rq.setAttribute("stats", d.stats()); rq.setAttribute("cats", d.byCategory()); rq.setAttribute("statuses", d.byStatus()); rq.setAttribute("workload", d.workload()); rq.setAttribute("monthly", d.monthly());
        } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp").forward(rq, rs);
    }
}
