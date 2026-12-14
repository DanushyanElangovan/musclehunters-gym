package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.model.Equipment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDao {

    public List<Equipment> findAll() {
        List<Equipment> items = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM equipment ORDER BY category, name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load equipment", e);
        }
        return items;
    }

    public void insert(Equipment e) {
        String sql = "INSERT INTO equipment(name, category, quantity, condition, purchased_on) VALUES (?,?,?,?,?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, e);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Could not add the equipment", ex);
        }
    }

    public void update(Equipment e) {
        String sql = "UPDATE equipment SET name = ?, category = ?, quantity = ?, condition = ?, purchased_on = ? WHERE id = ?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, e);
            ps.setInt(6, e.id());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Could not update the equipment", ex);
        }
    }

    public void delete(int id) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM equipment WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the equipment", e);
        }
    }

    public int totalUnits() {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(quantity),0) FROM equipment");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not total equipment", e);
        }
    }

    private void bind(PreparedStatement ps, Equipment e) throws SQLException {
        ps.setString(1, e.name().trim());
        ps.setString(2, e.category());
        ps.setInt(3, e.quantity());
        ps.setString(4, e.condition());
        ps.setString(5, e.purchasedOn() == null ? null : e.purchasedOn().format(Database.DATE));
    }

    private Equipment map(ResultSet rs) throws SQLException {
        String purchased = rs.getString("purchased_on");
        return new Equipment(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getInt("quantity"),
                rs.getString("condition"),
                purchased == null || purchased.isBlank() ? null : LocalDate.parse(purchased, Database.DATE));
    }
}
