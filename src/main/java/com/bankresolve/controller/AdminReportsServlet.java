package com.bankresolve.controller;
import com.bankresolve.dao.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/admin/reports")
public class AdminReportsServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try {
            ReportDAO r = new ReportDAO();
            rq.setAttribute("priorities", r.byPriority()); rq.setAttribute("avgRes", r.avgResolutionByCategory()); rq.setAttribute("sla", r.sla());
            rq.setAttribute("officers", r.officerPerformance()); rq.setAttribute("fb", r.feedbackStats()); rq.setAttribute("ratings", r.ratings()); rq.setAttribute("monthly", new AdminDAO().monthly());
        } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.getRequestDispatcher("/WEB-INF/views/reports-analytics.jsp").forward(rq, rs);
    }
}
