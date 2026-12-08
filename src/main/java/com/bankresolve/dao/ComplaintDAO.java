package com.bankresolve.dao;
import com.bankresolve.model.Complaint;
import com.bankresolve.service.ComplaintPriorityService;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
public class ComplaintDAO {
    private final ComplaintPriorityService priority = new ComplaintPriorityService();
    static List<Map<String, Object>> rows(ResultSet rs) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>(); ResultSetMetaData m = rs.getMetaData();
        while (rs.next()) { Map<String, Object> r = new LinkedHashMap<>(); for (int i = 1; i <= m.getColumnCount(); i++) r.put(m.getColumnLabel(i), rs.getObject(i)); out.add(r); }
        return out;
    }
    public List<Map<String, Object>> categories() throws SQLException {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("SELECT category_id,name FROM complaint_categories ORDER BY name"); ResultSet rs = ps.executeQuery()) { return rows(rs); }
    }
    public Integer customerId(int userId) throws SQLException {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("SELECT customer_id FROM customers WHERE user_id=?")) {
            ps.setInt(1, userId); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : null; }
        }
    }
    public String categoryName(int id) throws SQLException {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("SELECT name FROM complaint_categories WHERE category_id=?")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
        }
    }
    /** Active complaint by same customer, same category and same transaction reference. */
    public Map<String, Object> findDuplicate(int customerId, int categoryId, String txnRef) throws SQLException {
        if (txnRef == null || txnRef.isBlank()) return null;
        String sql = "SELECT complaint_id,reference_no,status FROM complaints WHERE customer_id=? AND category_id=? AND txn_ref=? AND status NOT IN ('RESOLVED','CLOSED') LIMIT 1";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, customerId); ps.setInt(2, categoryId); ps.setString(3, txnRef);
            try (ResultSet rs = ps.executeQuery()) { List<Map<String, Object>> l = rows(rs); return l.isEmpty() ? null : l.get(0); }
        }
    }
    /** Creates complaint + history + SLA + notifications + audit in ONE transaction. Reference is derived from the auto-increment id, so it is unique. */
    public int create(Complaint cp, int customerId, int userId) throws SQLException {
        String cat = categoryName(cp.getCategoryId());
        String prio = priority.suggest(cat, cp.getAmount(), cp.getTitle() + " " + cp.getDescription());
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int id;
                String ins = "INSERT INTO complaints(reference_no,customer_id,category_id,title,description,txn_ref,amount,txn_date,priority,document_path) VALUES(?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, "TMP" + UUID.randomUUID().toString().replace("-", "").substring(0, 15));
                    ps.setInt(2, customerId); ps.setInt(3, cp.getCategoryId()); ps.setString(4, cp.getTitle()); ps.setString(5, cp.getDescription());
                    ps.setString(6, cp.getTxnRef()); ps.setBigDecimal(7, cp.getAmount());
                    if (cp.getTxnDate() == null) ps.setNull(8, Types.DATE); else ps.setDate(8, java.sql.Date.valueOf(cp.getTxnDate()));
                    ps.setString(9, prio); ps.setString(10, cp.getDocumentPath()); ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE complaints SET reference_no=? WHERE complaint_id=?")) {
                    ps.setString(1, String.format("BNK-%d-%06d", java.time.Year.now().getValue(), id)); ps.setInt(2, id); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO complaint_history(complaint_id,old_status,new_status,changed_by,remarks) VALUES(?,NULL,'OPEN',?,'Complaint submitted')")) { ps.setInt(1, id); ps.setInt(2, userId); ps.executeUpdate(); }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO sla_records(complaint_id,deadline) VALUES(?,DATE_ADD(NOW(),INTERVAL ? HOUR))")) { ps.setInt(1, id); ps.setInt(2, new SlaSettingsDAO().hours(prio)); ps.executeUpdate(); }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO notifications(user_id,message) VALUES(?,?)")) { ps.setInt(1, userId); ps.setString(2, "Your complaint was submitted (priority " + prio + ")."); ps.executeUpdate(); }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO notifications(user_id,message) SELECT user_id,? FROM users WHERE role='ADMIN'")) { ps.setString(1, "New complaint received: " + cp.getTitle()); ps.executeUpdate(); }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO audit_logs(user_id,action,details) VALUES(?,'COMPLAINT_CREATED',?)")) { ps.setInt(1, userId); ps.setString(2, "complaint_id=" + id + " priority=" + prio); ps.executeUpdate(); }
                c.commit(); return id;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public List<Map<String, Object>> listByCustomer(int customerId, String status) throws SQLException {
        String sql = "SELECT c.complaint_id,c.reference_no,c.title,c.priority,c.status,c.created_at,k.name AS category FROM complaints c JOIN complaint_categories k ON k.category_id=c.category_id WHERE c.customer_id=?" + (status == null || status.isBlank() ? "" : " AND c.status=?") + " ORDER BY c.created_at DESC";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, customerId); if (status != null && !status.isBlank()) ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) { return rows(rs); }
        }
    }
    /** Returns null unless the complaint belongs to this customer. */
    public Map<String, Object> getForCustomer(int id, int customerId) throws SQLException {
        String sql = "SELECT c.*,k.name AS category,s.deadline FROM complaints c JOIN complaint_categories k ON k.category_id=c.category_id LEFT JOIN sla_records s ON s.complaint_id=c.complaint_id WHERE c.complaint_id=? AND c.customer_id=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); ps.setInt(2, customerId); try (ResultSet rs = ps.executeQuery()) { List<Map<String, Object>> l = rows(rs); return l.isEmpty() ? null : l.get(0); }
        }
    }
    public List<Map<String, Object>> history(int complaintId) throws SQLException {
        String sql = "SELECT h.old_status,h.new_status,h.remarks,h.changed_at,u.full_name AS changed_by FROM complaint_history h JOIN users u ON u.user_id=h.changed_by WHERE h.complaint_id=? ORDER BY h.changed_at,h.history_id";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) { ps.setInt(1, complaintId); try (ResultSet rs = ps.executeQuery()) { return rows(rs); } }
    }
    public boolean reopen(int id, int customerId, int userId) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int n;
                try (PreparedStatement ps = c.prepareStatement("UPDATE complaints SET status='REOPENED' WHERE complaint_id=? AND customer_id=? AND status='RESOLVED'")) { ps.setInt(1, id); ps.setInt(2, customerId); n = ps.executeUpdate(); }
                if (n == 1) {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO complaint_history(complaint_id,old_status,new_status,changed_by,remarks) VALUES(?,'RESOLVED','REOPENED',?,'Reopened by customer')")) { ps.setInt(1, id); ps.setInt(2, userId); ps.executeUpdate(); }
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO audit_logs(user_id,action,details) VALUES(?,'COMPLAINT_REOPENED',?)")) { ps.setInt(1, userId); ps.setString(2, "complaint_id=" + id); ps.executeUpdate(); }
                }
                c.commit(); return n == 1;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public Map<String, Object> findTransaction(String ref, int customerId) throws SQLException {
        String sql = "SELECT txn_ref,amount,txn_date,txn_type,payment_method,status FROM transactions WHERE txn_ref=? AND customer_id=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ref); ps.setInt(2, customerId); try (ResultSet rs = ps.executeQuery()) { List<Map<String, Object>> l = rows(rs); return l.isEmpty() ? null : l.get(0); }
        }
    }
    /** Customer answers an information request: WAITING_FOR_CUSTOMER -> IN_PROGRESS, recorded in history, officer notified. */
    public boolean reply(int id, int customerId, int userId, String text) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int n;
                try (PreparedStatement ps = c.prepareStatement("UPDATE complaints SET status='IN_PROGRESS' WHERE complaint_id=? AND customer_id=? AND status='WAITING_FOR_CUSTOMER'")) { ps.setInt(1, id); ps.setInt(2, customerId); n = ps.executeUpdate(); }
                if (n == 1) {
                    AdminDAO.exec(c, "INSERT INTO complaint_history(complaint_id,old_status,new_status,changed_by,remarks) VALUES(?,'WAITING_FOR_CUSTOMER','IN_PROGRESS',?,?)", id, userId, "Customer reply: " + text);
                    AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT a.officer_id,CONCAT('Customer replied on ',(SELECT reference_no FROM complaints WHERE complaint_id=?),'.') FROM assignments a WHERE a.complaint_id=? AND a.status='ACTIVE'", id, id);
                    AdminDAO.audit(c, userId, "CUSTOMER_REPLY", "complaint_id=" + id);
                }
                c.commit(); return n == 1;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    /** Stored file name if this user may see the complaint's document (owner, active officer, or admin); otherwise null. */
    public String documentPath(int id, String role, int userId) throws SQLException {
        List<Map<String, Object>> l;
        if ("CUSTOMER".equals(role)) l = AdminDAO.query("SELECT c.document_path FROM complaints c JOIN customers x ON x.customer_id=c.customer_id WHERE c.complaint_id=? AND x.user_id=?", id, userId);
        else if ("OFFICER".equals(role)) l = AdminDAO.query("SELECT c.document_path FROM complaints c JOIN assignments a ON a.complaint_id=c.complaint_id AND a.officer_id=? AND a.status='ACTIVE' WHERE c.complaint_id=?", userId, id);
        else if ("ADMIN".equals(role)) l = AdminDAO.query("SELECT document_path FROM complaints WHERE complaint_id=?", id);
        else return null;
        return l.isEmpty() ? null : (String) l.get(0).get("document_path");
    }
}
