package com.bankresolve.controller;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/customer/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        String role = rq.getServletPath().split("/")[1];
        rq.getRequestDispatcher("/WEB-INF/views/" + role + "-dashboard.jsp").forward(rq, rs);
    }
}
