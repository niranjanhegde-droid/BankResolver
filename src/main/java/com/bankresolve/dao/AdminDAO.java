package com.bankresolve.dao;
import com.bankresolve.service.StatusWorkflow;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
public class AdminDAO {
    private static final String FINAL = "('RESOLVED','CLOSED')";
    static List<Map<String, Object>> query(String sql, Object... args) throws SQLException {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            try (ResultSet rs = ps.executeQuery()) { return ComplaintDAO.rows(rs); }
        }
    }
    static void exec(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) { for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]); ps.executeUpdate(); }
    }
    static void audit(Connection c, int user, String action, String details) throws SQLException { exec(c, "INSERT INTO audit_logs(user_id,action,details) VALUES(?,?,?)", user, action, details); }
    public Map<String, Object> stats() throws SQLException {
        return query("SELECT COUNT(*) total, COALESCE(SUM(c.status='OPEN'),0) open_c, COALESCE(SUM(c.status='ASSIGNED'),0) assigned, COALESCE(SUM(c.status='IN_PROGRESS'),0) in_progress, COALESCE(SUM(c.status='RESOLVED'),0) resolved, COALESCE(SUM(c.status='ESCALATED'),0) escalated, COALESCE(SUM(c.status NOT IN " + FINAL + " AND s.deadline<NOW()),0) overdue, (SELECT COUNT(*) FROM users WHERE role='CUSTOMER') customers, (SELECT COUNT(*) FROM users WHERE role='OFFICER') officers, (SELECT ROUND(AVG(rating),1) FROM feedback) satisfaction, (SELECT ROUND(AVG(TIMESTAMPDIFF(MINUTE,c2.created_at,h.changed_at))/60,1) FROM complaint_history h JOIN complaints c2 ON c2.complaint_id=h.complaint_id WHERE h.new_status='RESOLVED') avg_hours FROM complaints c LEFT JOIN sla_records s ON s.complaint_id=c.complaint_id").get(0);
    }
    public List<Map<String, Object>> byCategory() throws SQLException { return query("SELECT k.name label,COUNT(*) value FROM complaints c JOIN complaint_categories k ON k.category_id=c.category_id GROUP BY k.name ORDER BY value DESC"); }
    public List<Map<String, Object>> byStatus() throws SQLException { return query("SELECT status label,COUNT(*) value FROM complaints GROUP BY status"); }
    public List<Map<String, Object>> workload() throws SQLException { return query("SELECT u.full_name label,COUNT(*) value FROM assignments a JOIN users u ON u.user_id=a.officer_id JOIN complaints c ON c.complaint_id=a.complaint_id WHERE a.status='ACTIVE' AND c.status NOT IN " + FINAL + " GROUP BY u.full_name"); }
    public List<Map<String, Object>> monthly() throws SQLException { return query("SELECT DATE_FORMAT(created_at,'%Y-%m') label,COUNT(*) value FROM complaints GROUP BY label ORDER BY label"); }
    public List<Map<String, Object>> complaints(String status, String priority, String q) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT c.complaint_id,c.reference_no,c.title,c.priority,c.status,k.name category,d.name department,ou.full_name officer,s.deadline FROM complaints c JOIN complaint_categories k ON k.category_id=c.category_id LEFT JOIN departments d ON d.department_id=k.department_id LEFT JOIN assignments a ON a.complaint_id=c.complaint_id AND a.status='ACTIVE' LEFT JOIN users ou ON ou.user_id=a.officer_id LEFT JOIN sla_records s ON s.complaint_id=c.complaint_id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) { sql.append(" AND c.status=?"); args.add(status); }
        if (priority != null && !priority.isBlank()) { sql.append(" AND c.priority=?"); args.add(priority); }
        if (q != null && !q.isBlank()) { sql.append(" AND (c.title LIKE ? OR c.reference_no LIKE ?)"); args.add("%" + q.trim() + "%"); args.add("%" + q.trim() + "%"); }
        return query(sql.append(" ORDER BY c.created_at DESC LIMIT 200").toString(), args.toArray());
    }
    public Map<String, Object> complaint(int id) throws SQLException {
        List<Map<String, Object>> l = query("SELECT c.*,k.name category,k.department_id dept_id,d.name department,ou.full_name officer,cu.full_name customer_name,s.deadline FROM complaints c JOIN complaint_categories k ON k.category_id=c.category_id LEFT JOIN departments d ON d.department_id=k.department_id JOIN customers x ON x.customer_id=c.customer_id JOIN users cu ON cu.user_id=x.user_id LEFT JOIN assignments a ON a.complaint_id=c.complaint_id AND a.status='ACTIVE' LEFT JOIN users ou ON ou.user_id=a.officer_id LEFT JOIN sla_records s ON s.complaint_id=c.complaint_id WHERE c.complaint_id=?", id);
        return l.isEmpty() ? null : l.get(0);
    }
    public List<Map<String, Object>> officers() throws SQLException {
        return query("SELECT u.user_id,u.full_name,u.department_id,u.is_senior,(SELECT COUNT(*) FROM assignments a JOIN complaints c ON c.complaint_id=a.complaint_id WHERE a.officer_id=u.user_id AND a.status='ACTIVE' AND c.status NOT IN " + FINAL + ") active_count FROM users u WHERE u.role='OFFICER' AND u.status='ACTIVE' ORDER BY u.full_name");
    }
    /** Assign or reassign. Moves OPEN/REOPENED to ASSIGNED. Returns null on success, else an error message. */
    public String assign(int id, int officerId, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                List<Map<String, Object>> cur; 
                try (PreparedStatement ps = c.prepareStatement("SELECT c.status,c.reference_no,x.user_id FROM complaints c JOIN customers x ON x.customer_id=c.customer_id WHERE c.complaint_id=? FOR UPDATE")) { ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { cur = ComplaintDAO.rows(rs); } }
                if (cur.isEmpty()) { c.rollback(); return "Complaint not found."; }
                String st = (String) cur.get(0).get("status"), ref = (String) cur.get(0).get("reference_no"); int custUser = ((Number) cur.get(0).get("user_id")).intValue();
                if (st.equals("RESOLVED") || st.equals("CLOSED")) { c.rollback(); return "Resolved or closed complaints cannot be assigned."; }
                try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users WHERE user_id=? AND role='OFFICER' AND status='ACTIVE'")) { ps.setInt(1, officerId); try (ResultSet rs = ps.executeQuery()) { if (!rs.next()) { c.rollback(); return "Select an active support officer."; } } }
                exec(c, "UPDATE assignments SET status='REASSIGNED' WHERE complaint_id=? AND status='ACTIVE'", id);
                exec(c, "INSERT INTO assignments(complaint_id,officer_id,assigned_by) VALUES(?,?,?)", id, officerId, adminId);
                if ((st.equals("OPEN") || st.equals("REOPENED")) && StatusWorkflow.canTransition(st, "ASSIGNED")) {
                    exec(c, "UPDATE complaints SET status='ASSIGNED' WHERE complaint_id=?", id);
                    exec(c, "INSERT INTO complaint_history(complaint_id,old_status,new_status,changed_by,remarks) VALUES(?,?,'ASSIGNED',?,'Assigned to officer')", id, st, adminId);
                    exec(c, "INSERT INTO notifications(user_id,message) VALUES(?,?)", custUser, "Complaint " + ref + " has been assigned to a support officer.");
                }
                exec(c, "INSERT INTO notifications(user_id,message) VALUES(?,?)", officerId, "Complaint " + ref + " was assigned to you.");
                audit(c, adminId, "COMPLAINT_ASSIGNED", "complaint_id=" + id + " officer_id=" + officerId);
                c.commit(); return null;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public void setPriority(int id, String priority, int hours, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                exec(c, "UPDATE complaints SET priority=? WHERE complaint_id=?", priority, id);
                exec(c, "UPDATE sla_records s JOIN complaints c ON c.complaint_id=s.complaint_id SET s.deadline=DATE_ADD(c.created_at,INTERVAL ? HOUR),s.breached=(DATE_ADD(c.created_at,INTERVAL ? HOUR)<NOW()) WHERE s.complaint_id=?", hours, hours, id);
                audit(c, adminId, "PRIORITY_UPDATED", "complaint_id=" + id + " priority=" + priority);
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    /** Admin may ESCALATE or CLOSE, subject to the workflow. Returns null on success. */
    public String adminStatus(int id, String to, String remarks, int adminId) throws SQLException {
        if (!to.equals("CLOSED") && !to.equals("ESCALATED")) return "Invalid status.";
        String rem = remarks == null || remarks.isBlank() ? "Updated by administrator" : (remarks.length() > 250 ? remarks.substring(0, 250) : remarks.trim());
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                List<Map<String, Object>> cur;
                try (PreparedStatement ps = c.prepareStatement("SELECT c.status,c.reference_no,x.user_id FROM complaints c JOIN customers x ON x.customer_id=c.customer_id WHERE c.complaint_id=? FOR UPDATE")) { ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { cur = ComplaintDAO.rows(rs); } }
                if (cur.isEmpty()) { c.rollback(); return "Complaint not found."; }
                String st = (String) cur.get(0).get("status"), ref = (String) cur.get(0).get("reference_no");
                if (!StatusWorkflow.canTransition(st, to)) { c.rollback(); return "Cannot move from " + st + " to " + to + "."; }
                exec(c, "UPDATE complaints SET status=? WHERE complaint_id=?", to, id);
                exec(c, "INSERT INTO complaint_history(complaint_id,old_status,new_status,changed_by,remarks) VALUES(?,?,?,?,?)", id, st, to, adminId, rem);
                if (to.equals("ESCALATED")) {
                    exec(c, "UPDATE sla_records SET escalated_at=NOW() WHERE complaint_id=?", id);
                    exec(c, "INSERT INTO notifications(user_id,message) SELECT z.user_id,? FROM users z WHERE z.role='OFFICER' AND z.is_senior=TRUE AND z.status='ACTIVE' AND (z.department_id IS NULL OR z.department_id=(SELECT k.department_id FROM complaints c2 JOIN complaint_categories k ON k.category_id=c2.category_id WHERE c2.complaint_id=?))", "Complaint " + ref + " was escalated by an administrator.", id);
                }
                exec(c, "INSERT INTO notifications(user_id,message) VALUES(?,?)", ((Number) cur.get(0).get("user_id")).intValue(), "Complaint " + ref + " is now " + to + ".");
                audit(c, adminId, "STATUS_UPDATED", "complaint_id=" + id + " " + st + "->" + to);
                c.commit(); return null;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public List<Map<String, Object>> users(String role) throws SQLException {
        return query("SELECT u.user_id,u.full_name,u.email,u.role,u.status,u.created_at,u.department_id,u.is_senior,d.name department FROM users u LEFT JOIN departments d ON d.department_id=u.department_id" + (role == null || role.isBlank() ? "" : " WHERE u.role=?") + " ORDER BY u.created_at DESC", role == null || role.isBlank() ? new Object[0] : new Object[]{role});
    }
    public void createOfficer(String name, String email, String hash, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try { exec(c, "INSERT INTO users(full_name,email,password_hash,role) VALUES(?,?,?,'OFFICER')", name, email, hash); audit(c, adminId, "USER_CREATED", "officer " + email); c.commit(); }
            catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public void setUserStatus(int id, String status, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) { exec(c, "UPDATE users SET status=? WHERE user_id=? AND user_id<>?", status, id, adminId); audit(c, adminId, "USER_STATUS", "user_id=" + id + " " + status); }
    }
    /** Deletes only accounts with no history (FK RESTRICT protects the rest). Returns false if protected. */
    public boolean deleteUser(int id, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                exec(c, "DELETE FROM customers WHERE user_id=?", id);
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE user_id=? AND role<>'ADMIN' AND user_id<>?")) { ps.setInt(1, id); ps.setInt(2, adminId); if (ps.executeUpdate() != 1) { c.rollback(); return false; } }
                audit(c, adminId, "USER_DELETED", "user_id=" + id); c.commit(); return true;
            } catch (SQLException e) { c.rollback(); if (e.getErrorCode() == 1451) return false; throw e; }
        }
    }
    public List<Map<String, Object>> slaList() throws SQLException {
        return query("SELECT c.complaint_id,c.reference_no,c.title,c.priority,c.status,s.deadline,s.breached,s.escalated_at,ou.full_name officer,TIMESTAMPDIFF(MINUTE,NOW(),s.deadline) mins_left FROM sla_records s JOIN complaints c ON c.complaint_id=s.complaint_id LEFT JOIN assignments a ON a.complaint_id=c.complaint_id AND a.status='ACTIVE' LEFT JOIN users ou ON ou.user_id=a.officer_id WHERE c.status NOT IN " + FINAL + " ORDER BY s.deadline");
    }
    /** Used by the scheduler: flags newly overdue complaints and notifies admins. Based on DB deadlines, so it is restart-safe. */
    public int markBreaches() throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                exec(c, "INSERT INTO notifications(user_id,message) SELECT u.user_id,CONCAT('SLA breached: ',c.reference_no) FROM sla_records s JOIN complaints c ON c.complaint_id=s.complaint_id JOIN users u ON u.role='ADMIN' WHERE s.breached=FALSE AND s.deadline<NOW() AND c.status NOT IN " + FINAL);
                int n;
                try (PreparedStatement ps = c.prepareStatement("UPDATE sla_records s JOIN complaints c ON c.complaint_id=s.complaint_id SET s.breached=TRUE WHERE s.breached=FALSE AND s.deadline<NOW() AND c.status NOT IN " + FINAL)) { n = ps.executeUpdate(); }
                c.commit(); return n;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public void createOfficer(String name, String email, String hash, Integer deptId, boolean senior, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try { exec(c, "INSERT INTO users(full_name,email,password_hash,role,department_id,is_senior) VALUES(?,?,?,'OFFICER',?,?)", name, email, hash, deptId, senior); audit(c, adminId, "USER_CREATED", "officer " + email + (senior ? " (senior)" : "")); c.commit(); }
            catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public void setOfficerProfile(int id, Integer deptId, boolean senior, int adminId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            exec(c, "UPDATE users SET department_id=?,is_senior=? WHERE user_id=? AND role='OFFICER'", deptId, senior, id);
            audit(c, adminId, "OFFICER_UPDATED", "user_id=" + id + " dept=" + deptId + " senior=" + senior);
        }
    }
}
