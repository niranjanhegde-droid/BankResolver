package com.bankresolve.dao;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
public class IncidentDAO {
    public List<Map<String, Object>> list() throws SQLException {
        return AdminDAO.query("SELECT i.incident_id,i.title,i.affected_service,i.severity,i.status,i.created_at,d.name department,(SELECT COUNT(*) FROM incident_complaints ic WHERE ic.incident_id=i.incident_id) affected FROM incidents i LEFT JOIN departments d ON d.department_id=i.department_id ORDER BY i.created_at DESC");
    }
    public Map<String, Object> get(int id) throws SQLException {
        List<Map<String, Object>> l = AdminDAO.query("SELECT i.*,d.name department,(SELECT COUNT(*) FROM incident_complaints ic WHERE ic.incident_id=i.incident_id) affected FROM incidents i LEFT JOIN departments d ON d.department_id=i.department_id WHERE i.incident_id=?", id);
        return l.isEmpty() ? null : l.get(0);
    }
    public List<Map<String, Object>> linked(int id) throws SQLException {
        return AdminDAO.query("SELECT c.complaint_id,c.reference_no,c.title,c.status,c.priority FROM incident_complaints ic JOIN complaints c ON c.complaint_id=ic.complaint_id WHERE ic.incident_id=? ORDER BY c.created_at DESC", id);
    }
    public List<Map<String, Object>> candidates(int id) throws SQLException {
        return AdminDAO.query("SELECT c.complaint_id,c.reference_no,c.title FROM complaints c WHERE c.status NOT IN ('RESOLVED','CLOSED') AND NOT EXISTS (SELECT 1 FROM incident_complaints ic WHERE ic.incident_id=? AND ic.complaint_id=c.complaint_id) ORDER BY c.created_at DESC LIMIT 100", id);
    }
    public int create(String title, String desc, String service, String severity, Integer deptId, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO incidents(title,description,affected_service,severity,department_id) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, title); ps.setString(2, desc); ps.setString(3, service); ps.setString(4, severity); ps.setObject(5, deptId); ps.executeUpdate();
                int id; try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                AdminDAO.audit(c, adminId, "INCIDENT_CREATED", "incident_id=" + id + " severity=" + severity);
                c.commit(); return id;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public void link(int incidentId, int complaintId, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            AdminDAO.exec(c, "INSERT IGNORE INTO incident_complaints(incident_id,complaint_id) VALUES(?,?)", incidentId, complaintId);
            AdminDAO.audit(c, adminId, "INCIDENT_LINKED", "incident_id=" + incidentId + " complaint_id=" + complaintId);
        }
    }
    public void unlink(int incidentId, int complaintId, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            AdminDAO.exec(c, "DELETE FROM incident_complaints WHERE incident_id=? AND complaint_id=?", incidentId, complaintId);
            AdminDAO.audit(c, adminId, "INCIDENT_UNLINKED", "incident_id=" + incidentId + " complaint_id=" + complaintId);
        }
    }
    /** Updates the incident and notifies affected customers. It never changes the status of the linked complaints. */
    public String update(int id, String status, String resolution, int adminId) throws SQLException {
        if (!Set.of("OPEN", "INVESTIGATING", "RESOLVED").contains(status)) return "Invalid status.";
        boolean noRes = resolution == null || resolution.isBlank();
        if (status.equals("RESOLVED") && noRes) return "Enter resolution details.";
        List<Map<String, Object>> t = AdminDAO.query("SELECT title FROM incidents WHERE incident_id=?", id);
        if (t.isEmpty()) return "Incident not found.";
        String msg = "Major incident update: " + t.get(0).get("title") + " is now " + status + ". Your complaint is still handled individually.";
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                AdminDAO.exec(c, "UPDATE incidents SET status=?,resolution=COALESCE(?,resolution) WHERE incident_id=?", status, noRes ? null : resolution.trim(), id);
                AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT DISTINCT x.user_id,? FROM incident_complaints ic JOIN complaints k ON k.complaint_id=ic.complaint_id JOIN customers x ON x.customer_id=k.customer_id WHERE ic.incident_id=?", msg.length() > 250 ? msg.substring(0, 250) : msg, id);
                AdminDAO.audit(c, adminId, "INCIDENT_UPDATED", "incident_id=" + id + " status=" + status);
                c.commit(); return null;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
}
