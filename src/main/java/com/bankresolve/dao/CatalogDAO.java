package com.bankresolve.dao;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
public class CatalogDAO {
    public List<Map<String, Object>> departments() throws SQLException { return AdminDAO.query("SELECT d.department_id,d.name,d.description,(SELECT COUNT(*) FROM complaint_categories k WHERE k.department_id=d.department_id) categories FROM departments d ORDER BY d.name"); }
    public List<Map<String, Object>> categories() throws SQLException { return AdminDAO.query("SELECT k.category_id,k.name,k.department_id,d.name department,(SELECT COUNT(*) FROM complaints c WHERE c.category_id=k.category_id) complaints FROM complaint_categories k LEFT JOIN departments d ON d.department_id=k.department_id ORDER BY k.name"); }
    /** Runs one change + audit; returns false when a foreign key protects the row. */
    public boolean run(int adminId, String action, String details, String sql, Object... args) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try { AdminDAO.exec(c, sql, args); AdminDAO.audit(c, adminId, action, details); c.commit(); return true; }
            catch (SQLException e) { c.rollback(); if (e.getErrorCode() == 1451) return false; throw e; }
        }
    }
}
