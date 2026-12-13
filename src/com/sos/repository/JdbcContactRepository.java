package com.sos.repository;

import com.sos.exception.AppException;
import com.sos.model.Contact;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcContactRepository implements ContactRepository {

    @Override
    public void save(Contact c) throws AppException {
        try (Connection con = Database.getConnection()) {
            if (c.getId() == 0) {
                String sql = "INSERT INTO contacts (user_id, name, phone, relation, priority) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, c.getUserId());
                    ps.setString(2, c.getName());
                    ps.setString(3, c.getPhone());
                    ps.setString(4, c.getRelation());
                    ps.setInt(5, c.getPriority());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) c.setId(keys.getInt(1));
                    }
                }
            } else {
                String sql = "UPDATE contacts SET name = ?, phone = ?, relation = ?, priority = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, c.getName());
                    ps.setString(2, c.getPhone());
                    ps.setString(3, c.getRelation());
                    ps.setInt(4, c.getPriority());
                    ps.setInt(5, c.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new AppException(500, "Could not save contact: " + e.getMessage());
        }
    }

    @Override
    public Contact findById(int id) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM contacts WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Contact> findAll() {
        return query("SELECT * FROM contacts ORDER BY id", -1);
    }

    @Override
    public List<Contact> findByUserId(int userId) {
        return query("SELECT * FROM contacts WHERE user_id = ? ORDER BY id", userId);
    }

    @Override
    public void delete(int id) throws AppException {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM contacts WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException(500, "Could not delete contact: " + e.getMessage());
        }
    }

    private List<Contact> query(String sql, int userId) {
        List<Contact> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (userId >= 0) ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
        return list;
    }

    private Contact map(ResultSet rs) throws SQLException {
        Contact c = new Contact(rs.getInt("user_id"), rs.getString("name"), rs.getString("phone"),
                rs.getString("relation"), rs.getInt("priority"));
        c.setId(rs.getInt("id"));
        return c;
    }
}
