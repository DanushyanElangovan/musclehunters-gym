package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Gym profile and preferences stored as key/value rows. */
public class SettingsDao {

    public Map<String, String> all() {
        Map<String, String> values = new LinkedHashMap<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT key, value FROM settings ORDER BY key");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                values.put(rs.getString("key"), rs.getString("value"));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load gym settings", e);
        }
        return values;
    }

    public String get(String key, String fallback) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT value FROM settings WHERE key = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getString(1) != null ? rs.getString(1) : fallback;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load setting " + key, e);
        }
    }

    public void save(Map<String, String> values) {
        String sql = "INSERT INTO settings(key, value) VALUES (?,?) ON CONFLICT(key) DO UPDATE SET value = excluded.value";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (Map.Entry<String, String> entry : values.entrySet()) {
                ps.setString(1, entry.getKey());
                ps.setString(2, entry.getValue());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save gym settings", e);
        }
    }
}
