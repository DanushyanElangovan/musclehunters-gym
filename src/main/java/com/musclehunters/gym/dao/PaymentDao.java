package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PaymentDao {

    private static final String SELECT = """
            SELECT pay.*, m.member_code, m.first_name || ' ' || m.last_name AS member_name, p.name AS plan_name
            FROM payments pay
            JOIN members m ON m.id = pay.member_id
            LEFT JOIN plans p ON p.id = pay.plan_id
            """;

    /** Records a payment and returns the generated invoice number. */
    public String record(int memberId, Integer planId, double amount, LocalDate paidOn, String method, String note) {
        String invoice = nextInvoice(paidOn);
        String sql = """
                INSERT INTO payments(invoice_no, member_id, plan_id, amount, paid_on, method, note)
                VALUES (?,?,?,?,?,?,?)""";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, invoice);
            ps.setInt(2, memberId);
            if (planId == null || planId <= 0) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, planId);
            }
            ps.setDouble(4, amount);
            ps.setString(5, paidOn.format(Database.DATE));
            ps.setString(6, method);
            ps.setString(7, note);
            ps.executeUpdate();
            return invoice;
        } catch (SQLException e) {
            throw new DataAccessException("Could not record the payment", e);
        }
    }

    public List<Payment> findAll(String search) {
        List<Payment> payments = new ArrayList<>();
        boolean filtered = search != null && !search.isBlank();
        String sql = SELECT + (filtered
                ? "WHERE lower(m.first_name || ' ' || m.last_name) LIKE ? OR lower(pay.invoice_no) LIKE ? "
                  + "OR lower(m.member_code) LIKE ? "
                : "") + " ORDER BY pay.paid_on DESC, pay.id DESC";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (filtered) {
                String like = "%" + search.trim().toLowerCase() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    payments.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load payments", e);
        }
        return payments;
    }

    public double revenueBetween(LocalDate from, LocalDate to) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COALESCE(SUM(amount),0) FROM payments WHERE paid_on BETWEEN ? AND ?")) {
            ps.setString(1, from.format(Database.DATE));
            ps.setString(2, to.format(Database.DATE));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not total revenue", e);
        }
    }

    /** Revenue per month for the last {@code months} months, oldest first. */
    public Map<String, Double> revenueByMonth(int months) {
        Map<String, Double> data = new LinkedHashMap<>();
        LocalDate cursor = LocalDate.now().withDayOfMonth(1).minusMonths(months - 1L);
        for (int i = 0; i < months; i++) {
            LocalDate start = cursor.plusMonths(i);
            String label = start.getMonth().name().substring(0, 3);
            data.put(label.substring(0, 1) + label.substring(1).toLowerCase(),
                    revenueBetween(start, start.withDayOfMonth(start.lengthOfMonth())));
        }
        return data;
    }

    private String nextInvoice(LocalDate date) {
        String prefix = "INV-" + date.getYear() + String.format("%02d", date.getMonthValue());
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM payments WHERE invoice_no LIKE ?")) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int count = rs.next() ? rs.getInt(1) : 0;
                return prefix + "-" + (1001 + count);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not create an invoice number", e);
        }
    }

    private Payment map(ResultSet rs) throws SQLException {
        return new Payment(
                rs.getInt("id"),
                rs.getString("invoice_no"),
                rs.getInt("member_id"),
                rs.getString("member_code"),
                rs.getString("member_name"),
                rs.getString("plan_name"),
                rs.getDouble("amount"),
                LocalDate.parse(rs.getString("paid_on"), Database.DATE),
                rs.getString("method"),
                rs.getString("note"));
    }
}
