package com.bankresolve.dao;
import com.bankresolve.model.User;
import com.bankresolve.util.DBConnection;
import java.sql.*;
public class UserDAO {
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT user_id,full_name,email,password_hash,role,status FROM users WHERE email=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = new User(); u.setId(rs.getInt(1)); u.setFullName(rs.getString(2)); u.setEmail(rs.getString(3));
                u.setPasswordHash(rs.getString(4)); u.setRole(rs.getString(5)); u.setStatus(rs.getString(6)); return u;
            }
        }
    }
    public void registerCustomer(String name, String email, String hash, String phone) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try (PreparedStatement u = c.prepareStatement("INSERT INTO users(full_name,email,password_hash,role) VALUES(?,?,?,'CUSTOMER')", Statement.RETURN_GENERATED_KEYS)) {
                u.setString(1, name); u.setString(2, email); u.setString(3, hash); u.executeUpdate();
                try (ResultSet k = u.getGeneratedKeys()) {
                    k.next();
                    try (PreparedStatement cu = c.prepareStatement("INSERT INTO customers(user_id,phone) VALUES(?,?)")) {
                        cu.setInt(1, k.getInt(1)); cu.setString(2, phone == null || phone.isBlank() ? null : phone); cu.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
    public void audit(Integer userId, String action, String details) {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("INSERT INTO audit_logs(user_id,action,details) VALUES(?,?,?)")) {
            if (userId == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, userId);
            ps.setString(2, action); ps.setString(3, details); ps.executeUpdate();
        } catch (SQLException ignored) {}
    }
}
