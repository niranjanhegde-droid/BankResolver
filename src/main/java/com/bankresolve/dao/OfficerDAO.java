package com.bankresolve.dao;
import com.bankresolve.service.StatusWorkflow;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
public class OfficerDAO {
    private static final Set<String> TARGETS = Set.of("IN_PROGRESS", "WAITING_FOR_CUSTOMER", "ESCALATED", "RESOLVED");
    private static final String ASSIGNED = " JOIN assignments a ON a.complaint_id=c.complaint_id AND a.officer_id=? AND a.status='ACTIVE' ";
    public Map<String, Object> stats(int officerId) throws SQLException {
        String sql = "SELECT COUNT(*) total, COALESCE(SUM(c.status='ASSIGNED'),0) assigned, COALESCE(SUM(c.status='IN_PROGRESS'),0) in_progress, COALESCE(SUM(c.status='ESCALATED'),0) escalated, COALESCE(SUM(c.status IN('RESOLVED','CLOSED')),0) done, COALESCE(SUM(c.status NOT IN('RESOLVED','CLOSED') AND s.deadline<NOW()),0) overdue FROM complaints c" + ASSIGNED + "LEFT JOIN sla_records s ON s.complaint_id=c.complaint_id";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) { ps.setInt(1, officerId); try (ResultSet rs = ps.executeQuery()) { return ComplaintDAO.rows(rs).get(0); } }
    }
    public List<Map<String, Object>> list(int officerId, String status, String priority, String q) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT c.complaint_id,c.reference_no,c.title,c.priority,c.status,c.created_at,k.name AS category,s.deadline,(c.status NOT IN('RESOLVED','CLOSED') AND s.deadline<NOW()) AS overdue,TIMESTAMPDIFF(MINUTE,NOW(),s.deadline) AS mins_left FROM complaints c" + ASSIGNED + "JOIN complaint_categories k ON k.category_id=c.category_id LEFT JOIN sla_records s ON s.complaint_id=c.complaint_id WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (status != null && !status.isBlank()) { sql.append(" AND c.status=?"); args.add(status); }
        if (priority != null && !priority.isBlank()) { sql.append(" AND c.priority=?"); args.add(priority); }
        if (q != null && !q.isBlank()) { sql.append(" AND (c.title LIKE ? OR c.reference_no LIKE ?)"); args.add("%" + q.trim() + "%"); args.add("%" + q.trim() + "%"); }
        sql.append(" ORDER BY FIELD(c.priority,'CRITICAL','HIGH','MEDIUM','LOW'),s.deadline");
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setInt(1, officerId); for (int i = 0; i < args.size(); i++) ps.setString(i + 2, args.get(i));
            try (ResultSet rs = ps.executeQuery()) { return ComplaintDAO.rows(rs); }
        }
    }
    /** Returns null unless the complaint is actively assigned to this officer. */
    public Map<String, Object> getAssigned(int id, int officerId) throws SQLException {
        String sql = "SELECT c.*,k.name AS category,s.deadline,u.full_name AS customer_name FROM complaints c" + ASSIGNED + "JOIN complaint_categories k ON k.category_id=c.category_id JOIN customers cu ON cu.customer_id=c.customer_id JOIN users u ON u.user_id=cu.user_id LEFT JOIN sla_records s ON s.complaint_id=c.complaint_id WHERE c.complaint_id=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, officerId); ps.setInt(2, id); try (ResultSet rs = ps.executeQuery()) { List<Map<String, Object>> l = ComplaintDAO.rows(rs); return l.isEmpty() ? null : l.get(0); }
        }
    }
    public Map<String, Object> transactionFor(String ref, int customerId) throws SQLException {
        if (ref == null) return null;
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("SELECT txn_ref,amount,txn_date,txn_type,payment_method,status FROM transactions WHERE txn_ref=? AND customer_id=?")) {
            ps.setString(1, ref); ps.setInt(2, customerId); try (ResultSet rs = ps.executeQuery()) { List<Map<String, Object>> l = ComplaintDAO.rows(rs); return l.isEmpty() ? null : l.get(0); }
        }
    }
    public List<Map<String, Object>> notes(int id) throws SQLException {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("SELECT n.note,n.created_at,u.full_name AS officer FROM investigation_notes n JOIN users u ON u.user_id=n.officer_id WHERE n.complaint_id=? ORDER BY n.created_at DESC,n.note_id DESC")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return ComplaintDAO.rows(rs); }
        }
    }
    public boolean addNote(int id, int officerId, String note) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int n;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO investigation_notes(complaint_id,officer_id,note) SELECT ?,?,? FROM assignments WHERE complaint_id=? AND officer_id=? AND status='ACTIVE'")) {
                    ps.setInt(1, id); ps.setInt(2, officerId); ps.setString(3, note); ps.setInt(4, id); ps.setInt(5, officerId); n = ps.executeUpdate();
                }
                if (n > 0) try (PreparedStatement ps = c.prepareStatement("INSERT INTO audit_logs(user_id,action,details) VALUES(?,'NOTE_ADDED',?)")) { ps.setInt(1, officerId); ps.setString(2, "complaint_id=" + id); ps.executeUpdate(); }
                c.commit(); return n > 0;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    private static String cut(String s, int n) { return s.length() <= n ? s : s.substring(0, n); }
    /** Validates assignment + workflow, then updates status, history, notifications, SLA and audit in one transaction. Returns null on success, else an error message. */
    public String changeStatus(int id, int officerId, String to, String remarks, String resolution) throws SQLException {
        if (!TARGETS.contains(to)) return "That status cannot be set by an officer.";
        if ("RESOLVED".equals(to) && (resolution == null || resolution.isBlank())) return "Enter the resolution details.";
        String rem = remarks == null || remarks.isBlank() ? "Status updated by officer" : cut(remarks.trim(), 250);
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                String cur, ref; int custUser;
                String sel = "SELECT c.status,c.reference_no,cu.user_id FROM complaints c" + ASSIGNED + "JOIN customers cu ON cu.customer_id=c.customer_id WHERE c.complaint_id=? FOR UPDATE";
                try (PreparedStatement ps = c.prepareStatement(sel)) {
                    ps.setInt(1, officerId); ps.setInt(2, id);
                    try (ResultSet rs = ps.executeQuery()) { if (!rs.next()) { c.rollback(); return "Complaint is not assigned to you."; } cur = rs.getString(1); ref = rs.getString(2); custUser = rs.getInt(3); }
                }
                if (!StatusWorkflow.canTransition(cur, to)) { c.rollback(); return "Cannot move from " + cur + " to " + to + "."; }
                try (PreparedStatement ps = c.prepareStatement("UPDATE complaints SET status=?,resolution=COALESCE(?,resolution) WHERE complaint_id=?")) {
                    ps.setString(1, to); ps.setString(2, "RESOLVED".equals(to) ? resolution.trim() : null); ps.setInt(3, id); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO complaint_history(complaint_id,old_status,new_status,changed_by,remarks) VALUES(?,?,?,?,?)")) {
                    ps.setInt(1, id); ps.setString(2, cur); ps.setString(3, to); ps.setInt(4, officerId); ps.setString(5, rem); ps.executeUpdate();
                }
                String msg = "WAITING_FOR_CUSTOMER".equals(to) ? "Additional information requested for " + ref + ": " + rem : "Complaint " + ref + " is now " + to + ".";
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO notifications(user_id,message) VALUES(?,?)")) { ps.setInt(1, custUser); ps.setString(2, cut(msg, 250)); ps.executeUpdate(); }
                if ("ESCALATED".equals(to)) {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE sla_records SET escalated_at=NOW() WHERE complaint_id=?")) { ps.setInt(1, id); ps.executeUpdate(); }
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO notifications(user_id,message) SELECT user_id,? FROM users WHERE role='ADMIN'")) { ps.setString(1, "Complaint " + ref + " was escalated."); ps.executeUpdate(); }
                    AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT z.user_id,? FROM users z WHERE z.role='OFFICER' AND z.is_senior=TRUE AND z.status='ACTIVE' AND z.user_id<>? AND (z.department_id IS NULL OR z.department_id=(SELECT k.department_id FROM complaints c2 JOIN complaint_categories k ON k.category_id=c2.category_id WHERE c2.complaint_id=?))", "Complaint " + ref + " was escalated by an officer.", officerId, id);
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO audit_logs(user_id,action,details) VALUES(?,'STATUS_UPDATED',?)")) { ps.setInt(1, officerId); ps.setString(2, "complaint_id=" + id + " " + cur + "->" + to); ps.executeUpdate(); }
                c.commit(); return null;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
}
