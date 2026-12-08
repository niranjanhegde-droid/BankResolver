package com.bankresolve.controller;
import com.bankresolve.dao.SlaSettingsDAO;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
@WebServlet("/admin/sla-settings")
public class AdminSlaSettingsServlet extends HttpServlet {
    private final SlaSettingsDAO dao = new SlaSettingsDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("settings", dao.all()); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.setAttribute("csrf", Csrf.token(rq.getSession())); HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); s.removeAttribute("flash");
        rq.getRequestDispatcher("/WEB-INF/views/sla-settings.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        User u = (User) rq.getSession().getAttribute("user"); Map<String, Integer> h = new LinkedHashMap<>(); String flash;
        try {
            for (String p : SlaSettingsDAO.PRIORITIES) { int v = Integer.parseInt(rq.getParameter("h_" + p).trim()); if (v < 1 || v > 720) throw new NumberFormatException(); h.put(p, v); }
            dao.save(h, "1".equals(rq.getParameter("recalc")), u.getId()); flash = "SLA hours saved.";
        } catch (NumberFormatException | NullPointerException e) { flash = "Enter whole hours between 1 and 720 for every priority."; }
        catch (java.sql.SQLException e) { flash = "Database error."; }
        rq.getSession().setAttribute("flash", flash); rs.sendRedirect(rq.getContextPath() + "/admin/sla-settings");
    }
}
