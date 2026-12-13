package com.sos.repository;

import com.sos.exception.AppException;
import com.sos.model.Alert;
import com.sos.model.Delivery;
import com.sos.model.Emergency;
import com.sos.model.EmergencyFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An Alert object is changed by two threads (the HTTP thread marks it resolved, the dispatcher thread
 * marks deliveries). The CSV version always handed out the SAME object; to keep that behaviour,
 * loaded alerts are remembered in a map (id -> Alert) so both threads share one object per alert.
 */
public class JdbcAlertRepository implements AlertRepository {
    private final Map<Integer, Alert> loaded = new HashMap<>();

    @Override
    public synchronized void save(Alert a) throws AppException {
        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (a.getId() == 0) {
                    String sql = "INSERT INTO alerts (user_id, category, location, description, message, created_at, resolved) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, a.getUserId());
                        ps.setString(2, a.getEmergency().getKey());
                        ps.setString(3, a.getLocation());
                        ps.setString(4, a.getDescription());
                        ps.setString(5, a.getMessage());
                        ps.setLong(6, a.getCreatedAt());
                        ps.setBoolean(7, a.isResolved());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) a.setId(keys.getInt(1));
                        }
                    }
                } else {
                    try (PreparedStatement ps = con.prepareStatement("UPDATE alerts SET resolved = ? WHERE id = ?")) {
                        ps.setBoolean(1, a.isResolved());
                        ps.setInt(2, a.getId());
                        ps.executeUpdate();
                    }
                }
                String sql = "INSERT INTO alert_deliveries (alert_id, position, contact_info, status) VALUES (?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE contact_info = VALUES(contact_info), status = VALUES(status)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    int pos = 0;
                    for (Delivery d : a.getDeliveriesSnapshot()) {
                        ps.setInt(1, a.getId());
                        ps.setInt(2, pos++);
                        ps.setString(3, d.getContactInfo());
                        ps.setString(4, d.getStatus());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
                loaded.put(a.getId(), a);
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AppException(500, "Could not save alert: " + e.getMessage());
        }
    }

    @Override
    public synchronized Alert findById(int id) {
        Alert cached = loaded.get(id);
        if (cached != null) return cached;
        List<Alert> list = query("SELECT * FROM alerts WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public synchronized List<Alert> findAll() {
        return query("SELECT * FROM alerts ORDER BY id", -1);
    }

    @Override
    public synchronized List<Alert> findByUserId(int userId) {
        return query("SELECT * FROM alerts WHERE user_id = ? ORDER BY id", userId);
    }

    @Override
    public synchronized void delete(int id) throws AppException {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM alerts WHERE id = ?")) {   // deliveries cascade
            ps.setInt(1, id);
            ps.executeUpdate();
            loaded.remove(id);
        } catch (SQLException e) {
            throw new AppException(500, "Could not delete alert: " + e.getMessage());
        }
    }

    private List<Alert> query(String sql, int param) {
        List<Alert> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param >= 0) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    Alert a = loaded.get(id);
                    if (a == null) {
                        a = map(con, rs);
                        loaded.put(id, a);
                    }
                    list.add(a);
                }
            }
        } catch (SQLException | AppException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
        return list;
    }

    private Alert map(Connection con, ResultSet rs) throws SQLException, AppException {
        int id = rs.getInt("id");
        List<Delivery> deliveries = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT contact_info, status FROM alert_deliveries WHERE alert_id = ? ORDER BY position")) {
            ps.setInt(1, id);
            try (ResultSet d = ps.executeQuery()) {
                while (d.next()) deliveries.add(new Delivery(d.getString("contact_info"), d.getString("status")));
            }
        }
        Emergency emergency = EmergencyFactory.create(rs.getString("category"));
        Alert a = new Alert(rs.getInt("user_id"), emergency, rs.getString("location"), rs.getString("description"),
                rs.getString("message"), rs.getLong("created_at"), deliveries, rs.getBoolean("resolved"));
        a.setId(id);
        return a;
    }
}
