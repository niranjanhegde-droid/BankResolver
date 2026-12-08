package com.bankresolve.controller;
import com.bankresolve.dao.ComplaintDAO;
import com.bankresolve.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.file.*;
@WebServlet({"/customer/document", "/officer/document", "/admin/document"})
public class DocumentServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
        User u = (User) rq.getSession().getAttribute("user"); String name;
        try { name = new ComplaintDAO().documentPath(Integer.parseInt(rq.getParameter("id")), u.getRole(), u.getId()); }
        catch (NumberFormatException e) { rs.sendError(400); return; } catch (java.sql.SQLException e) { rs.sendError(500); return; }
        // Stored names are server-generated UUIDs; anything else is refused (blocks path traversal).
        if (name == null || !name.matches("[0-9a-f\\-]{36}\\.(pdf|png|jpg|jpeg)")) { rs.sendError(404); return; }
        Path f = Paths.get(System.getProperty("user.home"), "bankresolve-uploads", name);
        if (!Files.isRegularFile(f)) { rs.sendError(404); return; }
        String ext = name.substring(name.lastIndexOf('.') + 1);
        rs.setContentType(ext.equals("pdf") ? "application/pdf" : ext.equals("png") ? "image/png" : "image/jpeg");
        rs.setHeader("Content-Disposition", "inline; filename=\"attachment." + ext + "\"");
        rs.setHeader("X-Content-Type-Options", "nosniff"); rs.setHeader("Content-Security-Policy", "sandbox");
        rs.setContentLengthLong(Files.size(f));
        Files.copy(f, rs.getOutputStream());
    }
}
