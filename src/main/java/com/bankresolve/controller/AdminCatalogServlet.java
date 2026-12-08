package com.bankresolve.controller;
import com.bankresolve.dao.CatalogDAO;
import com.bankresolve.model.User;
import com.bankresolve.util.Csrf;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/admin/departments")
public class AdminCatalogServlet extends HttpServlet {
    private final CatalogDAO dao = new CatalogDAO();
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws ServletException, IOException {
        try { rq.setAttribute("departments", dao.departments()); rq.setAttribute("categories", dao.categories()); } catch (Exception e) { rq.setAttribute("error", "Database unavailable."); }
        rq.setAttribute("csrf", Csrf.token(rq.getSession())); HttpSession s = rq.getSession(); rq.setAttribute("flash", s.getAttribute("flash")); s.removeAttribute("flash");
        rq.getRequestDispatcher("/WEB-INF/views/manage-departments.jsp").forward(rq, rs);
    }
    @Override protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        if (!Csrf.valid(rq)) { rs.sendError(403); return; }
        int me = ((User) rq.getSession().getAttribute("user")).getId(); String a = rq.getParameter("action"), name = rq.getParameter("name") == null ? "" : rq.getParameter("name").trim(), flash;
        try {
            switch (a == null ? "" : a) {
                case "addDept": flash = name.length() < 3 || name.length() > 80 ? "Department name must be 3-80 characters." : dao.run(me, "DEPARTMENT_CREATED", name, "INSERT INTO departments(name,description) VALUES(?,?)", name, rq.getParameter("description")) ? "Department added." : "Failed."; break;
                case "deleteDept": flash = dao.run(me, "DEPARTMENT_DELETED", "id=" + rq.getParameter("id"), "DELETE FROM departments WHERE department_id=?", Integer.parseInt(rq.getParameter("id"))) ? "Department deleted." : "Department is in use and cannot be deleted."; break;
                case "addCat": flash = name.length() < 2 || name.length() > 60 ? "Category name must be 2-60 characters." : dao.run(me, "CATEGORY_CREATED", name, "INSERT INTO complaint_categories(name,department_id) VALUES(?,?)", name, Integer.parseInt(rq.getParameter("departmentId"))) ? "Category added." : "Failed."; break;
                case "mapCat": flash = dao.run(me, "CATEGORY_REMAPPED", "id=" + rq.getParameter("id"), "UPDATE complaint_categories SET department_id=? WHERE category_id=?", Integer.parseInt(rq.getParameter("departmentId")), Integer.parseInt(rq.getParameter("id"))) ? "Category mapping updated." : "Failed."; break;
                case "deleteCat": flash = dao.run(me, "CATEGORY_DELETED", "id=" + rq.getParameter("id"), "DELETE FROM complaint_categories WHERE category_id=?", Integer.parseInt(rq.getParameter("id"))) ? "Category deleted." : "Category has complaints and cannot be deleted."; break;
                default: flash = "Unknown action.";
            }
        } catch (java.sql.SQLException e) { flash = e.getErrorCode() == 1062 ? "That name already exists." : "Database error."; }
        catch (NumberFormatException e) { flash = "Invalid request."; }
        rq.getSession().setAttribute("flash", flash); rs.sendRedirect(rq.getContextPath() + "/admin/departments");
    }
}
