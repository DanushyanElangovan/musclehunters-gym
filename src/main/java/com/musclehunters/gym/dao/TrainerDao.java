package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.model.Trainer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TrainerDao {

    public List<Trainer> findAll() {
        List<Trainer> trainers = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM trainers ORDER BY full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trainers.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load trainers", e);
        }
        return trainers;
    }

    public void insert(Trainer t) {
        String sql = """
                INSERT INTO trainers(full_name, specialty, phone, email, salary, joined_on, status)
                VALUES (?,?,?,?,?,?,?)""";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, t);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not add the trainer", e);
        }
    }

    public void update(Trainer t) {
        String sql = """
                UPDATE trainers SET full_name = ?, specialty = ?, phone = ?, email = ?, salary = ?,
                       joined_on = ?, status = ? WHERE id = ?""";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, t);
            ps.setInt(8, t.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the trainer", e);
        }
    }

    public void delete(int id) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM trainers WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the trainer", e);
        }
    }

    private void bind(PreparedStatement ps, Trainer t) throws SQLException {
        ps.setString(1, t.name().trim());
        ps.setString(2, t.specialty());
        ps.setString(3, t.phone());
        ps.setString(4, t.email());
        ps.setDouble(5, t.salary());
        ps.setString(6, t.joinedOn() == null ? null : t.joinedOn().format(Database.DATE));
        ps.setString(7, t.status() == null ? "ACTIVE" : t.status());
    }

    private Trainer map(ResultSet rs) throws SQLException {
        String joined = rs.getString("joined_on");
        return new Trainer(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("specialty"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getDouble("salary"),
                joined == null || joined.isBlank() ? null : LocalDate.parse(joined, Database.DATE),
                rs.getString("status"));
    }
}
