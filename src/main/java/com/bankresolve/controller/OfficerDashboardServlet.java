package com.bankresolve.controller;
import com.bankresolve.dao.OfficerDAO;
import com.bankresolve.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/officer/dashboard")
public class OfficerDashboardServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("stats", new OfficerDAO().stats(((User) rq.getSession().getAttribute("user")).getId())); }
        catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.getRequestDispatcher("/WEB-INF/views/officer-dashboard.jsp").forward(rq, rs);
    }
}
