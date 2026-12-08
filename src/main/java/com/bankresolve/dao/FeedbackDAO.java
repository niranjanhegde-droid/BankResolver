package com.bankresolve.dao;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
public class FeedbackDAO {
    public Map<String, Object> forComplaint(int id) throws SQLException {
        List<Map<String, Object>> l = AdminDAO.query("SELECT rating,comments,satisfied,created_at FROM feedback WHERE complaint_id=?", id);
        return l.isEmpty() ? null : l.get(0);
    }
    /** Only the owner of a CLOSED complaint can submit, once (UNIQUE complaint_id). Returns null on success, else an error message. */
    public String submit(int complaintId, int customerId, int userId, int rating, String comments, boolean satisfied) throws SQLException {
        if (rating < 1 || rating > 5) return "Rating must be 1 to 5.";
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int n;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO feedback(complaint_id,rating,comments,satisfied) SELECT complaint_id,?,?,? FROM complaints WHERE complaint_id=? AND customer_id=? AND status='CLOSED'")) {
                    ps.setInt(1, rating); ps.setString(2, comments); ps.setBoolean(3, satisfied); ps.setInt(4, complaintId); ps.setInt(5, customerId); n = ps.executeUpdate();
                }
                if (n == 0) { c.rollback(); return "Feedback is available only for your closed complaints."; }
                AdminDAO.audit(c, userId, "FEEDBACK_SUBMITTED", "complaint_id=" + complaintId + " rating=" + rating);
                c.commit(); return null;
            } catch (SQLException e) { c.rollback(); if (e.getErrorCode() == 1062) return "Feedback was already submitted for this complaint."; throw e; }
        }
    }
}
