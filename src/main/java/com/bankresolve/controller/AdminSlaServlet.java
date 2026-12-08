package com.bankresolve.controller;
import com.bankresolve.dao.AdminDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/admin/sla")
public class AdminSlaServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("items", new AdminDAO().slaList()); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.getRequestDispatcher("/WEB-INF/views/admin-sla.jsp").forward(rq, rs);
    }
}
