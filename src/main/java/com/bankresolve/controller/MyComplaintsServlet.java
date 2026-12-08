package com.bankresolve.controller;
import com.bankresolve.dao.ComplaintDAO;
import com.bankresolve.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/customer/my-complaints")
public class MyComplaintsServlet extends HttpServlet {
    private final ComplaintDAO dao = new ComplaintDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        User u = (User) rq.getSession().getAttribute("user");
        try {
            Integer cid = dao.customerId(u.getId());
            rq.setAttribute("complaints", cid == null ? java.util.List.of() : dao.listByCustomer(cid, rq.getParameter("status")));
        } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.getRequestDispatcher("/WEB-INF/views/my-complaints.jsp").forward(rq, rs);
    }
}
