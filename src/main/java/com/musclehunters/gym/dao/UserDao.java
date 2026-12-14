package com.musclehunters.gym.dao;

import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.db.Passwords;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDao {

    public record User(int id, String username, String displayName, String role) {
    }

    /** Returns the user when the username and password match, otherwise empty. */
    public Optional<User> authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE lower(username) = ?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username == null ? "" : username.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                boolean ok = Passwords.verify(password == null ? "" : password,
                        rs.getString("salt"), rs.getString("password_hash"));
                if (!ok) {
                    return Optional.empty();
                }
                return Optional.of(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("display_name"),
                        rs.getString("role")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not sign in", e);
        }
    }

    public void changePassword(int userId, String newPassword) {
        String salt = Passwords.newSalt();
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE users SET salt = ?, password_hash = ? WHERE id = ?")) {
            ps.setString(1, salt);
            ps.setString(2, Passwords.hash(newPassword, salt));
            ps.setInt(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not change the password", e);
        }
    }
}
