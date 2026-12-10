package com.usermanagement.dao;

import com.usermanagement.db.DBConnection;
import com.usermanagement.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    /* ---------- CREATE ---------- */
    public boolean insert(User user) {
        String sql = "INSERT INTO users (id, name, email) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error inserting user", e);
        }
    }

    /* ---------- READ ALL ---------- */
    public List<User> findAll() {
        String sql = "SELECT id, name, email FROM users ORDER BY name";
        List<User> users = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email")));
            }
            return users;

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching users", e);
        }
    }

    /* ---------- READ ONE ---------- */
    public User findById(String id) {
        String sql = "SELECT id, name, email FROM users WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getString("email"));
                }
            }
            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching user by id", e);
        }
    }

    /* ---------- UPDATE ---------- */
    public boolean update(User user) {
        String sql = "UPDATE users SET name = ?, email = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating user", e);
        }
    }

    /* ---------- DELETE ONE ---------- */
    public boolean delete(String id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user", e);
        }
    }

    /* ---------- DELETE BATCH ---------- */
    public int deleteBatch(List<String> ids) {
        if (ids == null || ids.isEmpty()) return 0;

        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (String id : ids) {
                ps.setString(1, id);
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            int deleted = 0;
            for (int r : results) {
                if (r > 0 || r == PreparedStatement.SUCCESS_NO_INFO) deleted++;
            }
            return deleted;

        } catch (SQLException e) {
            throw new RuntimeException("Error batch deleting users", e);
        }
    }
}