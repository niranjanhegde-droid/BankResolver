package com.bankresolve.dao;
import com.bankresolve.service.ComplaintPriorityService;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
/** SLA hours per priority, editable by admins (table sla_settings). Falls back to the built-in demo values if the table is unavailable. */
public class SlaSettingsDAO {
    public static final String[] PRIORITIES = {"CRITICAL", "HIGH", "MEDIUM", "LOW"};
    public List<Map<String, Object>> all() throws SQLException { return AdminDAO.query("SELECT priority,hours FROM sla_settings ORDER BY FIELD(priority,'CRITICAL','HIGH','MEDIUM','LOW')"); }
    public int hours(String priority) {
        try { List<Map<String, Object>> l = AdminDAO.query("SELECT hours FROM sla_settings WHERE priority=?", priority); if (!l.isEmpty()) return ((Number) l.get(0).get("hours")).intValue(); } catch (SQLException ignored) { }
        return new ComplaintPriorityService().slaHours(priority);
    }
    /** Saves the hours; optionally recalculates deadlines of complaints that are not yet resolved or closed. */
    public void save(Map<String, Integer> hours, boolean recalc, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                for (Map.Entry<String, Integer> e : hours.entrySet()) AdminDAO.exec(c, "UPDATE sla_settings SET hours=? WHERE priority=?", e.getValue(), e.getKey());
                if (recalc) AdminDAO.exec(c, "UPDATE sla_records s JOIN complaints c ON c.complaint_id=s.complaint_id JOIN sla_settings t ON t.priority=c.priority SET s.deadline=DATE_ADD(c.created_at,INTERVAL t.hours HOUR),s.breached=(DATE_ADD(c.created_at,INTERVAL t.hours HOUR)<NOW()),s.warned=FALSE WHERE c.status NOT IN ('RESOLVED','CLOSED')");
                AdminDAO.audit(c, adminId, "SLA_SETTINGS_UPDATED", hours.toString() + (recalc ? " recalculated" : ""));
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
}
