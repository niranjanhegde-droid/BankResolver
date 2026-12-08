package com.bankresolve.controller;
import com.bankresolve.dao.ComplaintDAO;
import com.bankresolve.model.*;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
@WebServlet("/customer/raise-complaint")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class RaiseComplaintServlet extends HttpServlet {
    private final ComplaintDAO dao = new ComplaintDAO();
    private static final Set<String> EXT = Set.of("pdf", "png", "jpg", "jpeg");
    private void show(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("categories", dao.categories()); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.setAttribute("csrf", Csrf.token(rq.getSession()));
        rq.getRequestDispatcher("/WEB-INF/views/raise-complaint.jsp").forward(rq, rs);
    }
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException { show(rq, rs); }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user");
        String title = trim(rq.getParameter("title")), desc = trim(rq.getParameter("description")), ref = trim(rq.getParameter("txnRef"));
        String err = null; Complaint cp = new Complaint();
        try {
            int cat = Integer.parseInt(rq.getParameter("categoryId")); cp.setCategoryId(cat);
            if (title.length() < 5 || title.length() > 150) err = "Title must be 5-150 characters.";
            else if (desc.length() < 10 || desc.length() > 2000) err = "Description must be 10-2000 characters.";
            else if (!ref.isEmpty() && !ref.matches("[A-Za-z0-9]{6,30}")) err = "Transaction reference must be 6-30 letters/digits.";
            String a = trim(rq.getParameter("amount"));
            if (err == null && !a.isEmpty()) { BigDecimal amt = new BigDecimal(a); if (amt.signum() < 0 || amt.scale() > 2) err = "Enter a valid amount."; else cp.setAmount(amt); }
            String d = trim(rq.getParameter("txnDate"));
            if (err == null && !d.isEmpty()) { LocalDate dt = LocalDate.parse(d); if (dt.isAfter(LocalDate.now())) err = "Transaction date cannot be in the future."; else cp.setTxnDate(dt); }
            if (err == null) {
                Integer custId = dao.customerId(u.getId());
                if (custId == null) { rs.sendError(403); return; }
                Map<String, Object> dup = dao.findDuplicate(custId, cat, ref);
                if (dup != null && !"1".equals(rq.getParameter("confirmDuplicate"))) { rq.setAttribute("duplicate", dup); show(rq, rs); return; }
                cp.setTitle(title); cp.setDescription(desc); cp.setTxnRef(ref.isEmpty() ? null : ref);
                cp.setDocumentPath(saveFile(rq.getPart("document")));
                int id = dao.create(cp, custId, u.getId());
                rs.sendRedirect(rq.getContextPath() + "/customer/complaint?id=" + id + "&new=1"); return;
            }
        } catch (IllegalArgumentException e) { err = e.getMessage() != null && e.getMessage().startsWith("File") ? e.getMessage() : "Please check the amount, date and category."; }
        catch (java.sql.SQLException e) { err = "Database error. Please try again."; }
        rq.setAttribute("error", err); show(rq, rs);
    }
    private static String trim(String s) { return s == null ? "" : s.trim(); }
    /** Validates type/size and stores under a random name outside the web root. */
    private String saveFile(Part p) throws IOException {
        if (p == null || p.getSize() == 0) return null;
        String name = p.getSubmittedFileName() == null ? "" : p.getSubmittedFileName();
        int dot = name.lastIndexOf('.'); String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
        if (!EXT.contains(ext)) throw new IllegalArgumentException("File must be PDF, PNG or JPG.");
        Path dir = Paths.get(System.getProperty("user.home"), "bankresolve-uploads"); Files.createDirectories(dir);
        String stored = UUID.randomUUID() + "." + ext;
        try (var in = p.getInputStream()) { Files.copy(in, dir.resolve(stored)); }
        return stored;
    }
}
