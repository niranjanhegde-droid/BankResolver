package com.bankresolve.controller;
import com.bankresolve.dao.AdminDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/admin/complaints")
public class AdminComplaintsServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("complaints", new AdminDAO().complaints(rq.getParameter("status"), rq.getParameter("priority"), rq.getParameter("q"))); }
        catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.getRequestDispatcher("/WEB-INF/views/admin-complaints.jsp").forward(rq, rs);
    }
}
