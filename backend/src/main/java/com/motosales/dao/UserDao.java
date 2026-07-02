package com.motosales.dao;

import com.motosales.model.User;
import com.motosales.util.DatabaseConnection;
import com.motosales.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDao extends DaoSupport {
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT id, full_name, email, password_hash, role, is_active FROM users WHERE email = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public User authenticate(String email, String password) throws SQLException {
        User user = findByEmail(email);
        if (user == null || !user.isActive() || !PasswordUtil.matches(password, user.getPasswordHash())) {
            return null;
        }
        return user;
    }

    public void createCustomer(String fullName, String email, String password) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, role, is_active) "
                + "VALUES (?, ?, ?, 'CUSTOMER', 1)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, fullName, email, PasswordUtil.hash(password));
            statement.executeUpdate();
        }
    }

    public User findOrCreateGoogleUser(String fullName, String email, String googleId) throws SQLException {
        User existing = findByEmail(email);
        if (existing != null) {
            return existing;
        }
        String sql = "INSERT INTO users (full_name, email, password_hash, role, is_active, google_id, email_verified) "
                + "VALUES (?, ?, '', 'CUSTOMER', 1, ?, 1)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, fullName, email, googleId);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    User user = new User();
                    user.setId(keys.getInt(1));
                    user.setFullName(fullName);
                    user.setEmail(email);
                    user.setRole("CUSTOMER");
                    user.setActive(true);
                    return user;
                }
            }
        }
        return findByEmail(email);
    }

    private User map(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("is_active"));
        return user;
    }
}
