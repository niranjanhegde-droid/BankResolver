package com.bankresolve.dao;
import java.sql.SQLException;
import java.util.*;
public class AuditLogDAO {
    public List<Map<String, Object>> list(String action) throws SQLException {
        String base = "SELECT l.log_id,l.action,l.details,l.created_at,COALESCE(u.full_name,'(anonymous)') user_name FROM audit_logs l LEFT JOIN users u ON u.user_id=l.user_id";
        return action == null || action.isBlank() ? AdminDAO.query(base + " ORDER BY l.log_id DESC LIMIT 200") : AdminDAO.query(base + " WHERE l.action=? ORDER BY l.log_id DESC LIMIT 200", action);
    }
    public List<Map<String, Object>> actions() throws SQLException { return AdminDAO.query("SELECT DISTINCT action FROM audit_logs ORDER BY action"); }
}
