package com.bankresolve.controller;
import com.bankresolve.dao.ComplaintDAO;
import com.bankresolve.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/customer/verify-transaction")
public class TransactionVerificationServlet extends HttpServlet {
    private final ComplaintDAO dao = new ComplaintDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        String ref = rq.getParameter("ref");
        if (ref != null && !ref.isBlank()) {
            try {
                User u = (User) rq.getSession().getAttribute("user"); Integer cid = dao.customerId(u.getId());
                rq.setAttribute("txn", cid == null ? null : dao.findTransaction(ref.trim(), cid)); rq.setAttribute("searched", true);
            } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        }
        rq.getRequestDispatcher("/WEB-INF/views/transaction-verification.jsp").forward(rq, rs);
    }
}
