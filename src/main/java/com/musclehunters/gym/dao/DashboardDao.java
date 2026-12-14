package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only aggregate queries that power the dashboard. */
public class DashboardDao {

    public record Stats(
            int totalMembers,
            int activeMembers,
            int expiringSoon,
            int expiredMembers,
            double revenueThisMonth,
            int visitsToday,
            int insideNow,
            int activeTrainers,
            int equipmentUnits) {
    }

    public Stats stats() {
        LocalDate today = LocalDate.now();
        LocalDate firstOfMonth = today.withDayOfMonth(1);
        try (Connection c = Database.connect()) {
            int total = scalar(c, "SELECT COUNT(*) FROM members");
            int frozen = scalar(c, "SELECT COUNT(*) FROM members WHERE status = 'FROZEN'");
            int expired = scalar(c, "SELECT COUNT(*) FROM members WHERE expiry_date < ? AND status <> 'FROZEN'", today.toString());
            int active = total - frozen - expired;
            int expiring = scalar(c,
                    "SELECT COUNT(*) FROM members WHERE status = 'ACTIVE' AND expiry_date >= ? AND expiry_date <= ?",
                    today.toString(), today.plusDays(7).toString());
            double revenue = money(c,
                    "SELECT COALESCE(SUM(amount),0) FROM payments WHERE paid_on BETWEEN ? AND ?",
                    firstOfMonth.toString(), today.toString());
            int visits = scalar(c, "SELECT COUNT(*) FROM attendance WHERE date(check_in) = ?", today.toString());
            int inside = scalar(c, "SELECT COUNT(*) FROM attendance WHERE check_out IS NULL");
            int trainers = scalar(c, "SELECT COUNT(*) FROM trainers WHERE status = 'ACTIVE'");
            int units = scalar(c, "SELECT COALESCE(SUM(quantity),0) FROM equipment");
            return new Stats(total, active, expiring, expired, revenue, visits, inside, trainers, units);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load dashboard statistics", e);
        }
    }

    public List<Member> expiringSoon(int days, int limit) {
        String sql = """
                SELECT m.*, p.name AS plan_name FROM members m
                LEFT JOIN plans p ON p.id = m.plan_id
                WHERE m.status = 'ACTIVE' AND m.expiry_date BETWEEN ? AND ?
                ORDER BY m.expiry_date LIMIT ?""";
        List<Member> members = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().toString());
            ps.setString(2, LocalDate.now().plusDays(days).toString());
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String dob = rs.getString("dob");
                    members.add(new Member(
                            rs.getInt("id"),
                            rs.getString("member_code"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("nic"),
                            rs.getString("gender"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            dob == null || dob.isBlank() ? null : LocalDate.parse(dob, Database.DATE),
                            rs.getInt("plan_id"),
                            rs.getString("plan_name"),
                            LocalDate.parse(rs.getString("join_date"), Database.DATE),
                            LocalDate.parse(rs.getString("expiry_date"), Database.DATE),
                            rs.getString("status"),
                            rs.getString("notes")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load upcoming renewals", e);
        }
        return members;
    }

    /** Plan name to number of members on that plan. */
    public Map<String, Integer> planDistribution() {
        Map<String, Integer> data = new LinkedHashMap<>();
        String sql = """
                SELECT p.name, COUNT(m.id) AS total FROM plans p
                LEFT JOIN members m ON m.plan_id = p.id
                GROUP BY p.id ORDER BY total DESC""";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.put(rs.getString("name"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load plan distribution", e);
        }
        return data;
    }

    private int scalar(Connection c, String sql, String... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private double money(Connection c, String sql, String... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }
}
