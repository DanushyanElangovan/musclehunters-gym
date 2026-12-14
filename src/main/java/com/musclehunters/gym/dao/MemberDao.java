package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MemberDao {

    private static final String SELECT = """
            SELECT m.*, p.name AS plan_name FROM members m
            LEFT JOIN plans p ON p.id = m.plan_id
            """;

    public List<Member> findAll(String search) {
        List<Member> members = new ArrayList<>();
        boolean filtered = search != null && !search.isBlank();
        String sql = SELECT + (filtered
                ? "WHERE lower(m.first_name || ' ' || m.last_name) LIKE ? OR lower(m.member_code) LIKE ? "
                  + "OR m.phone LIKE ? OR lower(m.nic) LIKE ? OR lower(p.name) LIKE ? "
                : "") + " ORDER BY m.id DESC";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (filtered) {
                String like = "%" + search.trim().toLowerCase() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
                ps.setString(4, like);
                ps.setString(5, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load members", e);
        }
        return members;
    }

    public Optional<Member> findById(int id) {
        return findOne("WHERE m.id = ?", id);
    }

    public Optional<Member> findByCode(String code) {
        return findOne("WHERE lower(m.member_code) = ?", code == null ? "" : code.trim().toLowerCase());
    }

    private Optional<Member> findOne(String where, Object value) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(SELECT + where)) {
            ps.setObject(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the member", e);
        }
    }

    public int insert(Member m) {
        String sql = """
                INSERT INTO members(member_code, first_name, last_name, nic, gender, phone, email,
                                    dob, plan_id, join_date, expiry_date, status, notes)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)""";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.code() == null || m.code().isBlank() ? nextCode() : m.code());
            bindCommon(ps, m, 2);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not add the member: " + rootMessage(e), e);
        }
    }

    public void update(Member m) {
        String sql = """
                UPDATE members SET first_name = ?, last_name = ?, nic = ?, gender = ?, phone = ?, email = ?,
                       dob = ?, plan_id = ?, join_date = ?, expiry_date = ?, status = ?, notes = ?
                WHERE id = ?""";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindCommon(ps, m, 1);
            ps.setInt(13, m.id());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the member: " + rootMessage(e), e);
        }
    }

    /** Binds the editable member fields starting at {@code offset} (1 for update, 2 for insert). */
    private void bindCommon(PreparedStatement ps, Member m, int offset) throws SQLException {
        ps.setString(offset, m.firstName().trim());
        ps.setString(offset + 1, m.lastName().trim());
        ps.setString(offset + 2, m.nic());
        ps.setString(offset + 3, m.gender());
        ps.setString(offset + 4, m.phone());
        ps.setString(offset + 5, m.email());
        ps.setString(offset + 6, m.dob() == null ? null : m.dob().format(Database.DATE));
        if (m.planId() > 0) {
            ps.setInt(offset + 7, m.planId());
        } else {
            ps.setNull(offset + 7, java.sql.Types.INTEGER);
        }
        ps.setString(offset + 8, m.joinDate().format(Database.DATE));
        ps.setString(offset + 9, m.expiryDate().format(Database.DATE));
        ps.setString(offset + 10, m.status() == null ? Member.ACTIVE : m.status());
        ps.setString(offset + 11, m.notes());
    }

    /** Next sequential membership number, e.g. MH-1021, based on the highest existing number. */
    public String nextCode() {
        int highest = 1000;
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT member_code FROM members");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String code = rs.getString(1);
                if (code == null) {
                    continue;
                }
                try {
                    highest = Math.max(highest, Integer.parseInt(code.replaceAll("[^0-9]", "")));
                } catch (NumberFormatException ignored) {
                    // custom membership numbers are skipped
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not generate a membership number", e);
        }
        return String.format("MH-%04d", highest + 1);
    }

    public void delete(int id) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the member", e);
        }
    }

    public void setStatus(int id, String status) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE members SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not change the member status", e);
        }
    }

    public void extendMembership(int id, int planId, LocalDate expiry) {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE members SET plan_id = ?, expiry_date = ?, status = 'ACTIVE' WHERE id = ?")) {
            ps.setInt(1, planId);
            ps.setString(2, expiry.format(Database.DATE));
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not extend the membership", e);
        }
    }

    private Member map(ResultSet rs) throws SQLException {
        String dob = rs.getString("dob");
        return new Member(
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
                rs.getString("notes"));
    }

    private static String rootMessage(SQLException e) {
        return e.getMessage() == null ? "unknown error" : e.getMessage();
    }
}
