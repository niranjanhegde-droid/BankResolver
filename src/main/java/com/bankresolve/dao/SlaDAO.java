package com.bankresolve.dao;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
/** Automatic SLA handling: early warning, auto-escalation on breach, second-level escalation. All driven by deadlines stored in MySQL (restart-safe). */
public class SlaDAO {
    private static final String ESC_STATES = "('OPEN','ASSIGNED','IN_PROGRESS','WAITING_FOR_CUSTOMER','REOPENED')";
    private static final String FROM = " FROM complaints c JOIN sla_records s ON s.complaint_id=c.complaint_id ";
    private static final String TO_OFFICER = " JOIN assignments a ON a.complaint_id=c.complaint_id AND a.status='ACTIVE' ";
    private static final String TO_ADMIN = " JOIN users u ON u.role='ADMIN' AND u.status='ACTIVE' ";
    private static final String TO_CUSTOMER = " JOIN customers x ON x.customer_id=c.customer_id ";
    /** WARN: last 25% of the SLA window, not yet breached. */
    private static final String W = " WHERE s.warned=FALSE AND s.breached=FALSE AND s.deadline>NOW() AND c.status NOT IN ('RESOLVED','CLOSED') AND TIMESTAMPDIFF(MINUTE,NOW(),s.deadline)<=0.25*TIMESTAMPDIFF(MINUTE,c.created_at,s.deadline) ";
    /** ESCALATE: breached, never escalated, still being worked on. */
    private static final String E = " WHERE s.breached=TRUE AND s.escalated_at IS NULL AND c.status IN " + ESC_STATES + " ";
    /** LEVEL 2: auto-escalated and overdue by more than the whole original SLA window. */
    private static final String L = " WHERE s.escalation_level=1 AND c.status NOT IN ('RESOLVED','CLOSED') AND TIMESTAMPDIFF(MINUTE,s.deadline,NOW())>TIMESTAMPDIFF(MINUTE,c.created_at,s.deadline) ";
    /** Returns {warned, escalated, level2}. */
    public int[] run() throws SQLException {
        List<Map<String, Object>> a = AdminDAO.query("SELECT user_id FROM users WHERE role='ADMIN' AND status='ACTIVE' ORDER BY user_id LIMIT 1");
        if (a.isEmpty()) return new int[]{0, 0, 0};
        List<Map<String, Object>> due = AdminDAO.query("SELECT c.complaint_id,c.reference_no,k.department_id" + FROM + " JOIN complaint_categories k ON k.category_id=c.category_id" + E);
        int admin = ((Number) a.get(0).get("user_id")).intValue();
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT a.officer_id,CONCAT('SLA due soon: ',c.reference_no)" + FROM + TO_OFFICER + W);
                AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT u.user_id,CONCAT('SLA due soon: ',c.reference_no)" + FROM + TO_ADMIN + W);
                int warned = upd(c, "UPDATE sla_records s JOIN complaints c ON c.complaint_id=s.complaint_id SET s.warned=TRUE" + W);

                AdminDAO.exec(c, "INSERT INTO complaint_history(complaint_id,old_status,new_status,changed_by,remarks) SELECT c.complaint_id,c.status,'ESCALATED',?,'Auto-escalated: SLA deadline breached'" + FROM + E, admin);
                AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT x.user_id,CONCAT('Your complaint ',c.reference_no,' was escalated because the target resolution time was missed.')" + FROM + TO_CUSTOMER + E);
                AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT a.officer_id,CONCAT('Auto-escalated (SLA breached): ',c.reference_no)" + FROM + TO_OFFICER + E);
                AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT u.user_id,CONCAT('Auto-escalated (SLA breached): ',c.reference_no)" + FROM + TO_ADMIN + E);
                int esc = upd(c, "UPDATE complaints c JOIN sla_records s ON s.complaint_id=c.complaint_id SET c.status='ESCALATED',s.escalated_at=NOW(),s.escalation_level=1" + E);
                for (Map<String, Object> d : due) assignSenior(c, d, admin);

                AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) SELECT u.user_id,CONCAT('Second-level escalation: ',c.reference_no,' is still unresolved')" + FROM + TO_ADMIN + L);
                int l2 = upd(c, "UPDATE sla_records s JOIN complaints c ON c.complaint_id=s.complaint_id SET s.escalation_level=2" + L);
                c.commit(); return new int[]{warned, esc, l2};
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    /** Escalation target: least-loaded active senior officer of the complaint's department (generalist seniors are used if none). */
    private static void assignSenior(Connection c, Map<String, Object> d, int admin) throws SQLException {
        int id = ((Number) d.get("complaint_id")).intValue();
        List<Map<String, Object>> s = AdminDAO.query("SELECT u.user_id FROM users u WHERE u.role='OFFICER' AND u.is_senior=TRUE AND u.status='ACTIVE' AND (u.department_id IS NULL OR u.department_id=?) ORDER BY (u.department_id IS NULL),(SELECT COUNT(*) FROM assignments a JOIN complaints c2 ON c2.complaint_id=a.complaint_id WHERE a.officer_id=u.user_id AND a.status='ACTIVE' AND c2.status NOT IN ('RESOLVED','CLOSED')) LIMIT 1", d.get("department_id"));
        if (s.isEmpty()) return;
        int sr = ((Number) s.get(0).get("user_id")).intValue();
        AdminDAO.exec(c, "UPDATE assignments SET status='REASSIGNED' WHERE complaint_id=? AND status='ACTIVE' AND officer_id<>?", id, sr);
        AdminDAO.exec(c, "INSERT INTO assignments(complaint_id,officer_id,assigned_by) SELECT ?,?,? FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM assignments WHERE complaint_id=? AND officer_id=? AND status='ACTIVE')", id, sr, admin, id, sr);
        AdminDAO.exec(c, "INSERT INTO notifications(user_id,message) VALUES(?,?)", sr, "Escalated to you (SLA breached): " + d.get("reference_no"));
    }
    private static int upd(Connection c, String sql) throws SQLException { try (PreparedStatement ps = c.prepareStatement(sql)) { return ps.executeUpdate(); } }
}
