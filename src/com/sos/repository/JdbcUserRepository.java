package com.sos.repository;

import com.sos.exception.AppException;
import com.sos.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcUserRepository implements UserRepository {

    @Override
    public void save(User u) throws AppException {
        try (Connection con = Database.getConnection()) {
            if (u.getId() == 0) {
                String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, u.getName());
                    ps.setString(2, u.getEmail());
                    ps.setString(3, u.getPassword());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) u.setId(keys.getInt(1));
                    }
                }
            } else {
                String sql = "UPDATE users SET name = ?, email = ?, password = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, u.getName());
                    ps.setString(2, u.getEmail());
                    ps.setString(3, u.getPassword());
                    ps.setInt(4, u.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new AppException(500, "Could not save user: " + e.getMessage());
        }
    }

    @Override
    public User findById(int id) {
        return queryOne("SELECT * FROM users WHERE id = ?", String.valueOf(id), true);
    }

    @Override
    public User findByEmail(String email) {
        return queryOne("SELECT * FROM users WHERE email = ?", email, false);
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void delete(int id) throws AppException {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException(500, "Could not delete user: " + e.getMessage());
        }
    }

    private User queryOne(String sql, String value, boolean numeric) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (numeric) ps.setInt(1, Integer.parseInt(value));
            else ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User(rs.getString("name"), rs.getString("email"), rs.getString("password"));
        u.setId(rs.getInt("id"));
        return u;
    }
}
