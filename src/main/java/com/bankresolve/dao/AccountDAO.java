package com.bankresolve.dao;
import com.bankresolve.util.DBConnection;
import java.sql.*;
import java.util.*;
public class AccountDAO {
    public Map<String, Object> profile(int userId) throws SQLException {
        List<Map<String, Object>> l = AdminDAO.query("SELECT u.full_name,u.email,u.role,c.phone,c.address,c.account_no FROM users u LEFT JOIN customers c ON c.user_id=u.user_id WHERE u.user_id=?", userId);
        return l.isEmpty() ? null : l.get(0);
    }
    public void updateProfile(int userId, boolean customer, String name, String phone, String address) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                AdminDAO.exec(c, "UPDATE users SET full_name=? WHERE user_id=?", name, userId);
                if (customer) AdminDAO.exec(c, "UPDATE customers SET phone=?,address=? WHERE user_id=?", phone.isEmpty() ? null : phone, address.isEmpty() ? null : address, userId);
                AdminDAO.audit(c, userId, "PROFILE_UPDATED", "user_id=" + userId);
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public String passwordHash(int userId) throws SQLException {
        List<Map<String, Object>> l = AdminDAO.query("SELECT password_hash FROM users WHERE user_id=?", userId);
        return l.isEmpty() ? null : (String) l.get(0).get("password_hash");
    }
    public void setPassword(int userId, String hash) throws SQLException {
        try (Connection c = DBConnection.get()) { AdminDAO.exec(c, "UPDATE users SET password_hash=? WHERE user_id=?", hash, userId); AdminDAO.audit(c, userId, "PASSWORD_CHANGED", "user_id=" + userId); }
    }
    public void createReset(int userId, String tokenHash) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                AdminDAO.exec(c, "UPDATE password_resets SET used=TRUE WHERE user_id=? AND used=FALSE", userId);
                AdminDAO.exec(c, "INSERT INTO password_resets(user_id,token_hash,expires_at) VALUES(?,?,DATE_ADD(NOW(),INTERVAL 30 MINUTE))", userId, tokenHash);
                AdminDAO.audit(c, userId, "PASSWORD_RESET_REQUESTED", "user_id=" + userId);
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public boolean validReset(String tokenHash) throws SQLException {
        return !AdminDAO.query("SELECT 1 FROM password_resets WHERE token_hash=? AND used=FALSE AND expires_at>NOW()", tokenHash).isEmpty();
    }
    /** Sets the new password and burns the token in one transaction. Returns false if the token is invalid, used or expired. */
    public boolean consumeReset(String tokenHash, String newHash) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                Integer uid = null;
                try (PreparedStatement ps = c.prepareStatement("SELECT user_id FROM password_resets WHERE token_hash=? AND used=FALSE AND expires_at>NOW() FOR UPDATE")) {
                    ps.setString(1, tokenHash); try (ResultSet rs = ps.executeQuery()) { if (rs.next()) uid = rs.getInt(1); }
                }
                if (uid == null) { c.rollback(); return false; }
                AdminDAO.exec(c, "UPDATE users SET password_hash=? WHERE user_id=?", newHash, uid);
                AdminDAO.exec(c, "UPDATE password_resets SET used=TRUE WHERE token_hash=?", tokenHash);
                AdminDAO.audit(c, uid, "PASSWORD_RESET", "user_id=" + uid);
                c.commit(); return true;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
}
