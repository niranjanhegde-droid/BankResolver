package com.bankresolve.dao;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
public class NotificationDAO {
    public List<Map<String, Object>> list(int userId) throws SQLException {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("SELECT notification_id,message,is_read,created_at FROM notifications WHERE user_id=? ORDER BY created_at DESC,notification_id DESC LIMIT 50")) {
            ps.setInt(1, userId); try (ResultSet rs = ps.executeQuery()) { return ComplaintDAO.rows(rs); }
        }
    }
    public void markRead(int userId, Integer notificationId) throws SQLException {
        String sql = "UPDATE notifications SET is_read=TRUE WHERE user_id=?" + (notificationId == null ? "" : " AND notification_id=?");
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId); if (notificationId != null) ps.setInt(2, notificationId); ps.executeUpdate();
        }
    }
    public int unreadCount(int userId) throws SQLException {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM notifications WHERE user_id=? AND is_read=FALSE")) {
            ps.setInt(1, userId); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }
    public List<Map<String, Object>> pendingEmails() throws SQLException {
        return AdminDAO.query("SELECT n.notification_id,n.message,u.email FROM notifications n JOIN users u ON u.user_id=n.user_id WHERE n.emailed=FALSE ORDER BY n.notification_id LIMIT 50");
    }
    public void markEmailed(int id) throws SQLException {
        try (Connection c = DBConnection.get()) { AdminDAO.exec(c, "UPDATE notifications SET emailed=TRUE WHERE notification_id=?", id); }
    }
}
