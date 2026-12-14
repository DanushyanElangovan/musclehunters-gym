package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.model.Plan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlanDao {

    public List<Plan> findAll() {
        String sql = "SELECT * FROM plans ORDER BY duration_days";
        List<Plan> plans = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                plans.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load membership plans", e);
        }
        return plans;
    }

    public Optional<Plan> findById(int id) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM plans WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the plan", e);
        }
    }

    public int insert(Plan plan) {
        String sql = "INSERT INTO plans(name, duration_days, price, description) VALUES (?,?,?,?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, plan);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the plan", e);
        }
    }

    public void update(Plan plan) {
        String sql = "UPDATE plans SET name = ?, duration_days = ?, price = ?, description = ? WHERE id = ?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, plan);
            ps.setInt(5, plan.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the plan", e);
        }
    }

    public void delete(int id) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM plans WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the plan", e);
        }
    }

    public int memberCount(int planId) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM members WHERE plan_id = ?")) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not count plan members", e);
        }
    }

    private void bind(PreparedStatement ps, Plan plan) throws SQLException {
        ps.setString(1, plan.name());
        ps.setInt(2, plan.durationDays());
        ps.setDouble(3, plan.price());
        ps.setString(4, plan.description());
    }

    private Plan map(ResultSet rs) throws SQLException {
        return new Plan(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("duration_days"),
                rs.getDouble("price"),
                rs.getString("description"));
    }
}
