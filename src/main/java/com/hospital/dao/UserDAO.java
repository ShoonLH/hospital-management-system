package com.hospital.dao;

import com.hospital.model.User;
import com.hospital.util.DatabaseConnection;
import com.hospital.util.PasswordHasher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    public Optional<User> authenticate(String username, String password) throws SQLException {

        String sql = "SELECT user_id, username, password_hash, full_name, role, email, phone, is_active " +
                     "FROM users WHERE username = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword = rs.getString("password_hash");

                    if (PasswordHasher.verify(password, storedPassword)) {
                        return Optional.of(mapRow(rs));
                    }
                }
            }
        }

        return Optional.empty();
    }

    public int createUser(String username, String password, String fullName,
                          User.Role role, String email, String phone) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return createUser(conn, username, password, fullName, role, email, phone);
        }
    }

    public int createUser(Connection conn, String username, String password, String fullName,
                          User.Role role, String email, String phone) throws SQLException {

        String sql = "INSERT INTO users " +
                     "(username, password_hash, full_name, role, email, phone) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);

            ps.setString(2, PasswordHasher.hash(password));

            ps.setString(3, fullName);
            ps.setString(4, role.name());
            ps.setString(5, email);
            ps.setString(6, phone);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to create user");
    }

    public List<User> findAll() throws SQLException {

        String sql = "SELECT user_id, username, full_name, role, email, phone, is_active " +
                     "FROM users ORDER BY user_id";

        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }

        return users;
    }

    public Optional<User> findById(int userId) throws SQLException {

        String sql = "SELECT user_id, username, full_name, role, email, phone, is_active " +
                     "FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }

        return Optional.empty();
    }

    public boolean updateProfile(int userId, String fullName, String email, String phone) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {

        User user = new User();

        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(User.Role.valueOf(rs.getString("role")));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setActive(rs.getBoolean("is_active"));

        return user;
    }
}
