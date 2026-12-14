package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.model.Attendance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AttendanceDao {

    private static final String SELECT = """
            SELECT a.*, m.member_code, m.first_name || ' ' || m.last_name AS member_name
            FROM attendance a JOIN members m ON m.id = a.member_id
            """;

    /** Checks a member in for today, unless they already have an open visit. */
    public boolean checkIn(int memberId) {
        if (openVisit(memberId).isPresent()) {
            return false;
        }
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO attendance(member_id, check_in) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, memberId);
            ps.setString(2, LocalDateTime.now().format(Database.DATE_TIME));
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            throw new DataAccessException("Could not check the member in", e);
        }
    }

    public Optional<Integer> openVisit(int memberId) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM attendance WHERE member_id = ? AND check_out IS NULL ORDER BY id DESC LIMIT 1")) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getInt(1)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read attendance", e);
        }
    }

    public Optional<Attendance> openVisitForMember(int memberId) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(SELECT +
                     "WHERE a.member_id = ? AND a.check_out IS NULL ORDER BY a.id DESC LIMIT 1")) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read attendance", e);
        }
    }

    public void checkOut(int attendanceId) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE attendance SET check_out = ? WHERE id = ? AND check_out IS NULL")) {
            ps.setString(1, LocalDateTime.now().format(Database.DATE_TIME));
            ps.setInt(2, attendanceId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not check the member out", e);
        }
    }

    public List<Attendance> findByDate(LocalDate date) {
        List<Attendance> visits = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(SELECT +
                     "WHERE date(a.check_in) = ? ORDER BY a.check_in DESC")) {
            ps.setString(1, date.format(Database.DATE));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    visits.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load attendance", e);
        }
        return visits;
    }

    public List<Attendance> recent(int limit) {
        List<Attendance> visits = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY a.check_in DESC LIMIT ?")) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    visits.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load attendance", e);
        }
        return visits;
    }

    public int countToday() {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM attendance WHERE date(check_in) = date('now','localtime')");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not count today's visits", e);
        }
    }

    public int countInside() {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM attendance WHERE check_out IS NULL");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not count members inside", e);
        }
    }

    private Attendance map(ResultSet rs) throws SQLException {
        String out = rs.getString("check_out");
        return new Attendance(
                rs.getInt("id"),
                rs.getInt("member_id"),
                rs.getString("member_code"),
                rs.getString("member_name"),
                LocalDateTime.parse(rs.getString("check_in"), Database.DATE_TIME),
                out == null ? null : LocalDateTime.parse(out, Database.DATE_TIME));
    }
}
