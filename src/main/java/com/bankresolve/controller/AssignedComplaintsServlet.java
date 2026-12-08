package com.bankresolve.controller;
import com.bankresolve.dao.OfficerDAO;
import com.bankresolve.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/officer/assigned-complaints")
public class AssignedComplaintsServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("complaints", new OfficerDAO().list(((User) rq.getSession().getAttribute("user")).getId(), rq.getParameter("status"), rq.getParameter("priority"), rq.getParameter("q"))); }
        catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.getRequestDispatcher("/WEB-INF/views/assigned-complaints.jsp").forward(rq, rs);
    }
}
